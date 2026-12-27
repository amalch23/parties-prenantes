package tn.tp.dev.partieprenante;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import org.apache.kafka.common.errors.TimeoutException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tn.tp.dev.partieprenante.application.ContextUnavailableException;
import tn.tp.dev.partieprenante.application.LivrableContext;
import tn.tp.dev.partieprenante.application.PlanningContext;
import tn.tp.dev.partieprenante.domain.PartiePrenanteRepository;
import tn.tp.dev.partieprenante.domain.ProjetChecker;
import tn.tp.dev.partieprenante.infrastructure.messaging.OutboxRepository;
import tn.tp.dev.partieprenante.infrastructure.messaging.EventProducer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:test", "eureka.client.enabled=false",
        "spring.kafka.admin.auto-create=false"})
@AutoConfigureMockMvc
class PartiePrenanteApiTest {

    @Autowired MockMvc mvc;
    @Autowired PartiePrenanteRepository repository;
    @Autowired OutboxRepository outbox;
    @Autowired EventProducer producer;
    @MockBean ProjetChecker projetChecker;
    @MockBean PlanningContext planning;
    @MockBean LivrableContext livrables;
    @MockBean KafkaTemplate<String, String> kafka;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        when(kafka.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.failedFuture(new TimeoutException("Kafka arrêté")));
        outbox.deleteAll();
        when(projetChecker.estActif("P1")).thenReturn(true);
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private MockHttpServletRequestBuilder identification(String projet) {
        return json(post("/parties-prenantes"), """
                {"projetId":"%s","nom":"Mme Trabelsi","type":"EXTERNE","role":"SPONSOR","email":"t@mail.com"}
                """.formatted(projet));
    }

    private String identifier() throws Exception {
        String body = mvc.perform(identification("P1")).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    @Test
    void scenarioComplet() throws Exception {
        String url = "/parties-prenantes/" + identifier();
        mvc.perform(json(put(url + "/evaluation"), "{\"pouvoir\":\"ELEVE\",\"interet\":\"ELEVE\"}"))
                .andExpect(jsonPath("$.strategie").value("GERER_ETROITEMENT"));
        mvc.perform(json(put(url + "/plan-engagement"), """
                {"engagementSouhaite":"LEADER","actions":[{"description":"Démo","echeance":"2027-01-15"}]}"""))
                .andExpect(status().isOk());
        mvc.perform(json(put(url + "/engagement"), "{\"niveau\":\"REFRACTAIRE\"}"))
                .andExpect(jsonPath("$.resistanceCritique").value(true));
        mvc.perform(json(post(url + "/feedbacks"), "{\"texte\":\"Bonne démo\"}")).andExpect(status().isCreated());
        mvc.perform(get(url)).andExpect(jsonPath("$.actions", hasSize(1)))
                .andExpect(jsonPath("$.engagementSouhaite").value("LEADER"));
        mvc.perform(get(url + "/feedbacks")).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/parties-prenantes?projetId=P1&strategie=GERER_ETROITEMENT")).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/parties-prenantes?projetId=P1&strategie=SURVEILLER")).andExpect(jsonPath("$", hasSize(0)));
        assertThat(outbox.findAll()).extracting(e -> JsonPath.<String>read(e.getMessage(), "$.eventName"))
                .containsExactly("PartiePrenanteIdentifiee", "PartiePrenanteClassee", "EngagementPlanifie",
                        "EngagementMisAJour", "ResistanceCritiqueDetectee", "FeedbackDonne");
    }

    @Test
    void lesErreursOntLeBonCode() throws Exception {
        String id = identifier();
        mvc.perform(identification("P1")).andExpect(status().isConflict());
        mvc.perform(identification("P9")).andExpect(status().isConflict());
        mvc.perform(json(post("/parties-prenantes"), "{}")).andExpect(status().isBadRequest());
        mvc.perform(get("/parties-prenantes/inconnu")).andExpect(status().isNotFound());
        mvc.perform(json(put("/parties-prenantes/" + id + "/evaluation"), "{\"pouvoir\":\"ELEVE\"}"))
                .andExpect(status().isConflict());
        when(projetChecker.estActif("P2")).thenThrow(new ContextUnavailableException("Projet", null));
        mvc.perform(identification("P2")).andExpect(status().isServiceUnavailable());
        assertThat(repository.count()).isEqualTo(1);
        assertThat(outbox.count()).isEqualTo(1);
    }

    @Test
    void leRegistreDUnProjetClotureNeChangePlus() throws Exception {
        String url = "/parties-prenantes/" + identifier();
        when(projetChecker.estActif("P1")).thenReturn(false);
        mvc.perform(json(put(url + "/engagement"), "{\"niveau\":\"LEADER\"}")).andExpect(status().isConflict());
        mvc.perform(json(post(url + "/feedbacks"), "{\"texte\":\"Trop tard\"}")).andExpect(status().isConflict());
        mvc.perform(get(url)).andExpect(jsonPath("$.engagementActuel").value("NON_INFORME"));
    }

    @Test
    void leTableauDeBordResisteALaPanneDUnContexte() throws Exception {
        String url = "/parties-prenantes/" + identifier() + "/tableau-de-bord";
        when(planning.avancement("P1")).thenReturn(new PlanningContext.Avancement(60, List.of()));
        when(livrables.lister("P1")).thenThrow(new ContextUnavailableException("Livrable", null));
        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(jsonPath("$.avancement.pourcentage").value(60))
                .andExpect(jsonPath("$.livrables").isEmpty())
                .andExpect(jsonPath("$.strategie").doesNotExist())
                .andExpect(jsonPath("$.engagementActuel").doesNotExist());
    }

    @Test
    void leSponsorValideUnLivrableConnu() throws Exception {
        String id = identifier();
        when(livrables.valider("P1", "L1", id)).thenReturn(Optional.of(new LivrableContext.Livrable("L1", "Prototype", true)));
        when(livrables.valider("P1", "L9", id)).thenReturn(Optional.empty());
        mvc.perform(put("/parties-prenantes/" + id + "/livrables/L1/validation")).andExpect(jsonPath("$.valide").value(true));
        mvc.perform(put("/parties-prenantes/" + id + "/livrables/L9/validation")).andExpect(status().isConflict());
    }

    @Test
    void siKafkaEstArreteLEvenementAttendDansLOutbox() throws Exception {
        identifier();
        producer.publishPending();
        assertThat(outbox.findTop50ByPublishedAtIsNullOrderById()).hasSize(1);
        when(kafka.send(anyString(), anyString(), anyString())).thenReturn(CompletableFuture.completedFuture(null));
        producer.publishPending();
        assertThat(outbox.findTop50ByPublishedAtIsNullOrderById()).isEmpty();
    }
}
