package tn.tp.dev.partieprenante.domain.event;

public record ResistanceCritiqueDetectee(EventHeader header, String nom) implements DomainEvent {
}
