package tn.tp.dev.partieprenante.application;

import java.util.List;
import tn.tp.dev.partieprenante.domain.PartiePrenante;
import tn.tp.dev.partieprenante.domain.vo.ActionEngagement;
import tn.tp.dev.partieprenante.domain.vo.Evaluation;
import tn.tp.dev.partieprenante.domain.vo.Interet;
import tn.tp.dev.partieprenante.domain.vo.NiveauEngagement;
import tn.tp.dev.partieprenante.domain.vo.Pouvoir;
import tn.tp.dev.partieprenante.domain.vo.RolePartiePrenante;
import tn.tp.dev.partieprenante.domain.vo.StrategieGestion;
import tn.tp.dev.partieprenante.domain.vo.TypePartiePrenante;

public record FichePartiePrenante(String id, String projetId, String utilisateurId, String nom,
                                  TypePartiePrenante type, RolePartiePrenante role, String email,
                                  Pouvoir pouvoir, Interet interet, StrategieGestion strategie,
                                  NiveauEngagement engagementActuel, NiveauEngagement engagementSouhaite,
                                  boolean resistanceCritique,
                                  List<ActionEngagement> actions) {

    static FichePartiePrenante from(PartiePrenante p) {
        Evaluation e = p.getEvaluation();
        return new FichePartiePrenante(p.getId(), p.getProjetId(), p.getUtilisateurId(), p.getNom(), p.getType(),
                p.getRole(), p.getEmail().value(),
                e == null ? null : e.pouvoir(), e == null ? null : e.interet(), e == null ? null : e.strategie(),
                p.getEngagementActuel(), p.getEngagementSouhaite(), p.estResistanceCritique(),
                p.getActions());
    }
}
