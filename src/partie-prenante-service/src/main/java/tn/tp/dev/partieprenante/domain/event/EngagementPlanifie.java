package tn.tp.dev.partieprenante.domain.event;

import tn.tp.dev.partieprenante.domain.vo.NiveauEngagement;

public record EngagementPlanifie(EventHeader header, NiveauEngagement actuel, NiveauEngagement souhaite) implements DomainEvent {
}
