package tn.tp.dev.partieprenante.domain.event;

import tn.tp.dev.partieprenante.domain.vo.NiveauEngagement;

public record EngagementMisAJour(EventHeader header, NiveauEngagement oldLevel, NiveauEngagement newLevel) implements DomainEvent {
}
