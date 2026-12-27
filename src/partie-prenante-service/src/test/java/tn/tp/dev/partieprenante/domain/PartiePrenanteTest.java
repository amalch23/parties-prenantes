package tn.tp.dev.partieprenante.domain;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import tn.tp.dev.partieprenante.domain.event.PartiePrenanteIdentifiee;
import tn.tp.dev.partieprenante.domain.event.ResistanceCritiqueDetectee;
import tn.tp.dev.partieprenante.domain.vo.ActionEngagement;
import tn.tp.dev.partieprenante.domain.vo.Evaluation;
import tn.tp.dev.partieprenante.domain.vo.Interet;
import tn.tp.dev.partieprenante.domain.vo.NiveauEngagement;
import tn.tp.dev.partieprenante.domain.vo.PlanEngagement;
import tn.tp.dev.partieprenante.domain.vo.Pouvoir;
import tn.tp.dev.partieprenante.domain.vo.RolePartiePrenante;
import tn.tp.dev.partieprenante.domain.vo.StrategieGestion;
import tn.tp.dev.partieprenante.domain.vo.TypePartiePrenante;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PartiePrenanteTest {

    private final PartiePrenanteFactory factory = new PartiePrenanteFactory();

    private PartiePrenante sponsor() {
        PartiePrenante p = factory.identifier("P1", "Mme Trabelsi", TypePartiePrenante.EXTERNE,
                RolePartiePrenante.SPONSOR, "t@mail.com", null);
        p.pullEvents();
        return p;
    }

    private PlanEngagement plan(NiveauEngagement souhaite) {
        return new PlanEngagement(souhaite, List.of(new ActionEngagement("Démo", LocalDate.of(2027, 1, 15))));
    }

    @ParameterizedTest
    @CsvSource({"ELEVE,ELEVE,GERER_ETROITEMENT", "ELEVE,FAIBLE,SATISFAIRE",
            "FAIBLE,ELEVE,TENIR_INFORME", "FAIBLE,FAIBLE,SURVEILLER"})
    void laStrategieSuitLaMatrice(Pouvoir pouvoir, Interet interet, StrategieGestion expected) {
        assertThat(new Evaluation(pouvoir, interet).strategie()).isEqualTo(expected);
    }

    @Test
    void uneNouvellePartiePrenanteEstNonInformeeEtAnnoncee() {
        PartiePrenante p = factory.identifier("P1", "Ali", TypePartiePrenante.INTERNE,
                RolePartiePrenante.MEMBRE_EQUIPE, "ali@mail.com", "u1");
        assertThat(p.getEngagementActuel()).isEqualTo(NiveauEngagement.NON_INFORME);
        assertThat(p.pullEvents()).hasOnlyElementsOfType(PartiePrenanteIdentifiee.class).hasSize(1);
    }

    @Test
    void laFactoryRefuseUnObjetInvalide() {
        assertThatThrownBy(() -> factory.identifier(" ", "Ali", TypePartiePrenante.INTERNE,
                RolePartiePrenante.SPONSOR, "a@b.tn", null)).isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> factory.identifier("P1", "Ali", TypePartiePrenante.EXTERNE,
                RolePartiePrenante.MEMBRE_EQUIPE, "a@b.tn", null)).hasMessageContaining("interne");
        assertThatThrownBy(() -> factory.identifier("P1", "Ali", TypePartiePrenante.INTERNE,
                RolePartiePrenante.SPONSOR, "pas-un-email", null)).hasMessageContaining("email");
    }

    @Test
    void onNeClassePasSansPouvoirEtInteret() {
        assertThatThrownBy(() -> new Evaluation(Pouvoir.ELEVE, null)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void onNePlanifiePasAvantDEvaluer() {
        assertThatThrownBy(() -> sponsor().planifierEngagement(plan(NiveauEngagement.LEADER)))
                .hasMessageContaining("avant de planifier");
    }

    @Test
    void lEngagementSouhaiteNePeutPasRegresser() {
        PartiePrenante p = sponsor();
        p.evaluer(new Evaluation(Pouvoir.ELEVE, Interet.ELEVE));
        p.mettreAJourEngagement(NiveauEngagement.FAVORABLE);
        assertThatThrownBy(() -> p.planifierEngagement(plan(NiveauEngagement.NEUTRE)))
                .isInstanceOf(BusinessRuleException.class);
        p.planifierEngagement(plan(NiveauEngagement.LEADER));
        assertThat(p.getEngagementSouhaite()).isEqualTo(NiveauEngagement.LEADER);
    }

    @Test
    void refractaireEtPouvoirEleveSignaleUneSeuleFois() {
        PartiePrenante p = sponsor();
        p.mettreAJourEngagement(NiveauEngagement.REFRACTAIRE);
        assertThat(p.pullEvents()).noneMatch(e -> e instanceof ResistanceCritiqueDetectee);
        p.evaluer(new Evaluation(Pouvoir.ELEVE, Interet.FAIBLE));
        assertThat(p.pullEvents()).filteredOn(e -> e instanceof ResistanceCritiqueDetectee).hasSize(1);
        p.evaluer(new Evaluation(Pouvoir.ELEVE, Interet.ELEVE));
        assertThat(p.pullEvents()).noneMatch(e -> e instanceof ResistanceCritiqueDetectee);
    }

    @ParameterizedTest
    @CsvSource({"CLIENT,true", "SPONSOR,true", "UTILISATEUR_FINAL,false", "REGULATEUR,false"})
    void seulsLeClientEtLeSponsorValident(RolePartiePrenante role, boolean expected) {
        PartiePrenante p = factory.identifier("P1", "Ali", TypePartiePrenante.EXTERNE, role, "a@b.tn", null);
        assertThat(p.peutValiderLivrable()).isEqualTo(expected);
    }
}
