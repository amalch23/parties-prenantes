package tn.tp.dev.partieprenante.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import tn.tp.dev.partieprenante.domain.vo.ActionEngagement;
import tn.tp.dev.partieprenante.domain.vo.Interet;
import tn.tp.dev.partieprenante.domain.vo.NiveauEngagement;
import tn.tp.dev.partieprenante.domain.vo.PlanEngagement;
import tn.tp.dev.partieprenante.domain.vo.Pouvoir;
import tn.tp.dev.partieprenante.domain.vo.RolePartiePrenante;
import tn.tp.dev.partieprenante.domain.vo.TypePartiePrenante;

public final class Requests {

    private Requests() {
    }

    public record Identifier(@NotBlank @Size(max = 50) String projetId, @NotBlank @Size(max = 100) String nom,
                             @NotNull TypePartiePrenante type, @NotNull RolePartiePrenante role,
                             @NotBlank @Size(max = 200) String email, @Size(max = 50) String utilisateurId) {
    }

    public record Evaluer(Pouvoir pouvoir, Interet interet) {
    }

    public record Action(@NotBlank @Size(max = 255) String description, @NotNull LocalDate echeance) {
    }

    public record Planifier(@NotNull NiveauEngagement engagementSouhaite, List<@jakarta.validation.Valid Action> actions) {
        PlanEngagement toPlan() {
            return new PlanEngagement(engagementSouhaite, actions == null ? List.of()
                    : actions.stream().map(a -> new ActionEngagement(a.description(), a.echeance())).toList());
        }
    }

    public record Engagement(@NotNull NiveauEngagement niveau) {
    }

    public record Feedback(@NotBlank @Size(max = 255) String texte) {
    }
}
