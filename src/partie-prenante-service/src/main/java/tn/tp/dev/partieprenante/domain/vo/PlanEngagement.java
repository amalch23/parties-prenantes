package tn.tp.dev.partieprenante.domain.vo;

import java.util.List;
import tn.tp.dev.partieprenante.domain.BusinessRuleException;

public record PlanEngagement(NiveauEngagement engagementSouhaite, List<ActionEngagement> actions) {

    public PlanEngagement {
        if (engagementSouhaite == null || actions == null || actions.isEmpty()) {
            throw new BusinessRuleException("Un plan d'engagement a un engagement souhaité et au moins une action");
        }
        actions = List.copyOf(actions);
    }
}
