package tn.tp.dev.partieprenante.domain;

import org.springframework.stereotype.Component;
import tn.tp.dev.partieprenante.domain.vo.AdresseEmail;
import tn.tp.dev.partieprenante.domain.vo.RolePartiePrenante;
import tn.tp.dev.partieprenante.domain.vo.TypePartiePrenante;

@Component
public class PartiePrenanteFactory {

    public PartiePrenante identifier(String projetId, String nom, TypePartiePrenante type,
                                     RolePartiePrenante role, String email, String utilisateurId) {
        if (projetId == null || projetId.isBlank()) {
            throw new BusinessRuleException("Une partie prenante appartient toujours à un projet");
        }
        if (nom == null || nom.isBlank() || type == null || role == null) {
            throw new BusinessRuleException("Le nom, le type et le rôle sont obligatoires");
        }
        if (role == RolePartiePrenante.MEMBRE_EQUIPE && type != TypePartiePrenante.INTERNE) {
            throw new BusinessRuleException("Un membre d'équipe est une partie prenante interne");
        }
        return new PartiePrenante(projetId, nom.strip(), type, role, new AdresseEmail(email), utilisateurId);
    }
}
