package tn.tp.dev.partieprenante.domain.vo;

import jakarta.persistence.Embeddable;
import java.time.LocalDate;
import tn.tp.dev.partieprenante.domain.BusinessRuleException;

@Embeddable
public record ActionEngagement(String description, LocalDate echeance) {

    public ActionEngagement {
        if (description == null || description.isBlank() || echeance == null) {
            throw new BusinessRuleException("Une action d'engagement a une description et une échéance");
        }
    }
}
