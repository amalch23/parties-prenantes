package tn.tp.dev.partieprenante.application;

import java.util.List;
import tn.tp.dev.partieprenante.domain.Feedback;
import tn.tp.dev.partieprenante.domain.vo.RolePartiePrenante;

public record TableauDeBord(String id, String projetId, String nom, RolePartiePrenante role, boolean peutValider,
                            PlanningContext.Avancement avancement, List<LivrableContext.Livrable> livrables,
                            List<Feedback> feedbacks) {
}
