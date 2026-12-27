package tn.tp.dev.partieprenante.domain.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import tn.tp.dev.partieprenante.domain.BusinessRuleException;

@Embeddable
public record AdresseEmail(@Column(name = "email") String value) {

    public AdresseEmail {
        if (value == null || !value.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new BusinessRuleException("Adresse email invalide : " + value);
        }
    }
}
