package tn.tp.dev.partieprenante.application;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.tp.dev.partieprenante.domain.Feedback;
import tn.tp.dev.partieprenante.domain.FeedbackRepository;
import tn.tp.dev.partieprenante.domain.PartiePrenante;
import tn.tp.dev.partieprenante.domain.PartiePrenanteFactory;
import tn.tp.dev.partieprenante.domain.PartiePrenanteRepository;
import tn.tp.dev.partieprenante.domain.RegistreService;
import tn.tp.dev.partieprenante.domain.BusinessRuleException;
import tn.tp.dev.partieprenante.domain.vo.Evaluation;
import tn.tp.dev.partieprenante.domain.vo.Interet;
import tn.tp.dev.partieprenante.domain.vo.NiveauEngagement;
import tn.tp.dev.partieprenante.domain.vo.PlanEngagement;
import tn.tp.dev.partieprenante.domain.vo.Pouvoir;
import tn.tp.dev.partieprenante.domain.vo.RolePartiePrenante;
import tn.tp.dev.partieprenante.domain.vo.StrategieGestion;
import tn.tp.dev.partieprenante.domain.vo.TypePartiePrenante;

@Service
public class PartiePrenanteService {

    private final PartiePrenanteFactory factory;
    private final RegistreService registre;
    private final PartiePrenanteRepository repository;
    private final FeedbackRepository feedbacks;
    private final Recorder recorder;
    private final PlanningContext planning;
    private final LivrableContext livrables;

    public PartiePrenanteService(PartiePrenanteFactory factory, RegistreService registre,
                                 PartiePrenanteRepository repository, FeedbackRepository feedbacks,
                                 Recorder recorder, PlanningContext planning,
                                 LivrableContext livrables) {
        this.factory = factory;
        this.registre = registre;
        this.repository = repository;
        this.feedbacks = feedbacks;
        this.recorder = recorder;
        this.planning = planning;
        this.livrables = livrables;
    }

    public FichePartiePrenante identifier(String projetId, String nom, TypePartiePrenante type,
                                          RolePartiePrenante role, String email, String utilisateurId) {
        PartiePrenante partiePrenante = factory.identifier(projetId, nom, type, role, email, utilisateurId);
        registre.verifierInscription(partiePrenante);
        recorder.save(partiePrenante);
        return FichePartiePrenante.from(partiePrenante);
    }

    @Transactional(readOnly = true)
    public List<FichePartiePrenante> consulterRegistre(String projetId, StrategieGestion strategie) {
        return repository.findByProjetIdOrderByNom(projetId).stream()
                .filter(p -> strategie == null
                        || p.getEvaluation() != null && p.getEvaluation().strategie() == strategie)
                .map(FichePartiePrenante::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public FichePartiePrenante consulter(String id) {
        return FichePartiePrenante.from(load(id));
    }

    public FichePartiePrenante evaluer(String id, Pouvoir pouvoir, Interet interet) {
        return update(id, p -> p.evaluer(new Evaluation(pouvoir, interet)));
    }

    public FichePartiePrenante planifierEngagement(String id, PlanEngagement plan) {
        return update(id, p -> p.planifierEngagement(plan));
    }

    public FichePartiePrenante mettreAJourEngagement(String id, NiveauEngagement niveau) {
        return update(id, p -> p.mettreAJourEngagement(niveau));
    }

    public Feedback donnerFeedback(String id, String commentaire) {
        registre.verifierProjetActif(load(id).getProjetId());
        return recorder.update(id, p -> feedbacks.save(p.donnerFeedback(commentaire)));
    }

    @Transactional(readOnly = true)
    public List<Feedback> consulterFeedbacks(String id) {
        load(id);
        return feedbacks.findByPartiePrenanteIdOrderByDonneLe(id);
    }

    public TableauDeBord consulterTableauDeBord(String id) {
        PartiePrenante p = load(id);
        return new TableauDeBord(id, p.getProjetId(), p.getNom(), p.getRole(), p.peutValiderLivrable(),
                ifAvailable(() -> planning.avancement(p.getProjetId())),
                ifAvailable(() -> livrables.lister(p.getProjetId())),
                feedbacks.findByPartiePrenanteIdOrderByDonneLe(id));
    }

    public LivrableContext.Livrable validerLivrable(String id, String livrableId) {
        PartiePrenante p = load(id);
        p.verifierPeutValiderLivrable();
        registre.verifierProjetActif(p.getProjetId());
        return livrables.valider(p.getProjetId(), livrableId, id)
                .orElseThrow(() -> new BusinessRuleException("Livrable inconnu dans ce projet : " + livrableId));
    }

    private static <T> T ifAvailable(Supplier<T> reader) {
        try {
            return reader.get();
        } catch (ContextUnavailableException e) {
            return null;
        }
    }

    private FichePartiePrenante update(String id, Consumer<PartiePrenante> action) {
        registre.verifierProjetActif(load(id).getProjetId());
        return recorder.update(id, p -> {
            action.accept(p);
            return FichePartiePrenante.from(p);
        });
    }

    private PartiePrenante load(String id) {
        return repository.findById(id).orElseThrow(() -> new PartiePrenanteNotFoundException(id));
    }
}
