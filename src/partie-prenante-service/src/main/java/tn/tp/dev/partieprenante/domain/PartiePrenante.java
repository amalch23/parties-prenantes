package tn.tp.dev.partieprenante.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import tn.tp.dev.partieprenante.domain.event.DomainEvent;
import tn.tp.dev.partieprenante.domain.event.EventHeader;
import tn.tp.dev.partieprenante.domain.event.EngagementMisAJour;
import tn.tp.dev.partieprenante.domain.event.EngagementPlanifie;
import tn.tp.dev.partieprenante.domain.event.FeedbackDonne;
import tn.tp.dev.partieprenante.domain.event.PartiePrenanteClassee;
import tn.tp.dev.partieprenante.domain.event.PartiePrenanteIdentifiee;
import tn.tp.dev.partieprenante.domain.event.ResistanceCritiqueDetectee;
import tn.tp.dev.partieprenante.domain.vo.ActionEngagement;
import tn.tp.dev.partieprenante.domain.vo.AdresseEmail;
import tn.tp.dev.partieprenante.domain.vo.Evaluation;
import tn.tp.dev.partieprenante.domain.vo.NiveauEngagement;
import tn.tp.dev.partieprenante.domain.vo.PlanEngagement;
import tn.tp.dev.partieprenante.domain.vo.Pouvoir;
import tn.tp.dev.partieprenante.domain.vo.RolePartiePrenante;
import tn.tp.dev.partieprenante.domain.vo.TypePartiePrenante;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"projet_id", "nom"}))
public class PartiePrenante {

    @Id
    private String id;
    @Version
    private Long version;
    @Column(name = "projet_id", nullable = false)
    private String projetId;
    private String utilisateurId;
    @Column(nullable = false)
    private String nom;
    @Enumerated(EnumType.STRING)
    private TypePartiePrenante type;
    @Enumerated(EnumType.STRING)
    private RolePartiePrenante role;
    @Enumerated(EnumType.STRING)
    private NiveauEngagement engagementActuel;
    @Enumerated(EnumType.STRING)
    private NiveauEngagement engagementSouhaite;
    @Embedded
    private AdresseEmail email;
    @Embedded
    private Evaluation evaluation;
    @ElementCollection
    private List<ActionEngagement> actions = new ArrayList<>();
    @Transient
    private final List<DomainEvent> events = new ArrayList<>();

    protected PartiePrenante() {
    }

    PartiePrenante(String projetId, String nom, TypePartiePrenante type, RolePartiePrenante role,
                   AdresseEmail email, String utilisateurId) {
        this.id = UUID.randomUUID().toString();
        this.projetId = projetId;
        this.nom = nom;
        this.type = type;
        this.role = role;
        this.email = email;
        this.utilisateurId = utilisateurId;
        this.engagementActuel = NiveauEngagement.NON_INFORME;
        events.add(new PartiePrenanteIdentifiee(header(), nom, type, role, email.value()));
    }

    public void evaluer(Evaluation newEvaluation) {
        boolean alreadyCritical = estResistanceCritique();
        this.evaluation = newEvaluation;
        events.add(new PartiePrenanteClassee(header(), newEvaluation.pouvoir(), newEvaluation.interet(), newEvaluation.strategie()));
        signalerResistance(alreadyCritical);
    }

    public void planifierEngagement(PlanEngagement plan) {
        if (evaluation == null) {
            throw new BusinessRuleException("Évaluer le pouvoir et l'intérêt avant de planifier l'engagement");
        }
        if (plan.engagementSouhaite().estInferieurA(engagementActuel)) {
            throw new BusinessRuleException("L'engagement souhaité ne peut pas être inférieur à l'engagement actuel");
        }
        this.engagementSouhaite = plan.engagementSouhaite();
        this.actions.clear();
        this.actions.addAll(plan.actions());
        events.add(new EngagementPlanifie(header(), engagementActuel, engagementSouhaite));
    }

    public void mettreAJourEngagement(NiveauEngagement newLevel) {
        if (newLevel == null) {
            throw new BusinessRuleException("Le niveau d'engagement est obligatoire");
        }
        if (newLevel == engagementActuel) {
            return;
        }
        boolean alreadyCritical = estResistanceCritique();
        NiveauEngagement oldLevel = engagementActuel;
        this.engagementActuel = newLevel;
        events.add(new EngagementMisAJour(header(), oldLevel, newLevel));
        signalerResistance(alreadyCritical);
    }

    public Feedback donnerFeedback(String commentaire) {
        Feedback feedback = new Feedback(id, commentaire);
        events.add(new FeedbackDonne(header(), feedback.getId(), commentaire));
        return feedback;
    }

    public boolean peutValiderLivrable() {
        return role == RolePartiePrenante.CLIENT || role == RolePartiePrenante.SPONSOR;
    }

    public void verifierPeutValiderLivrable() {
        if (!peutValiderLivrable()) {
            throw new BusinessRuleException("Seul un client ou un sponsor peut valider un livrable");
        }
    }

    public boolean estResistanceCritique() {
        return engagementActuel == NiveauEngagement.REFRACTAIRE
                && evaluation != null && evaluation.pouvoir() == Pouvoir.ELEVE;
    }

    public List<DomainEvent> pullEvents() {
        List<DomainEvent> copy = List.copyOf(events);
        events.clear();
        return copy;
    }

    private void signalerResistance(boolean alreadyCritical) {
        if (estResistanceCritique() && !alreadyCritical) {
            events.add(new ResistanceCritiqueDetectee(header(), nom));
        }
    }

    private EventHeader header() {
        return EventHeader.of(id, projetId);
    }

    public String getId() { return id; }
    public String getProjetId() { return projetId; }
    public String getUtilisateurId() { return utilisateurId; }
    public String getNom() { return nom; }
    public TypePartiePrenante getType() { return type; }
    public RolePartiePrenante getRole() { return role; }
    public NiveauEngagement getEngagementActuel() { return engagementActuel; }
    public NiveauEngagement getEngagementSouhaite() { return engagementSouhaite; }
    public AdresseEmail getEmail() { return email; }
    public Evaluation getEvaluation() { return evaluation; }
    public List<ActionEngagement> getActions() { return List.copyOf(actions); }
}
