package tn.tp.dev.partieprenante.domain.vo;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import tn.tp.dev.partieprenante.domain.BusinessRuleException;

@Embeddable
public record Evaluation(@Enumerated(EnumType.STRING) Pouvoir pouvoir,
                         @Enumerated(EnumType.STRING) Interet interet) {

    public Evaluation {
        if (pouvoir == null || interet == null) {
            throw new BusinessRuleException("Il faut évaluer le pouvoir ET l'intérêt pour classer une partie prenante");
        }
    }

    public StrategieGestion strategie() {
        if (pouvoir == Pouvoir.ELEVE) {
            return interet == Interet.ELEVE ? StrategieGestion.GERER_ETROITEMENT : StrategieGestion.SATISFAIRE;
        }
        return interet == Interet.ELEVE ? StrategieGestion.TENIR_INFORME : StrategieGestion.SURVEILLER;
    }
}
