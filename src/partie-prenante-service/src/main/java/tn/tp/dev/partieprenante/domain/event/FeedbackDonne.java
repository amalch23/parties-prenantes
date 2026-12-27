package tn.tp.dev.partieprenante.domain.event;

public record FeedbackDonne(EventHeader header, String feedbackId, String commentaire) implements DomainEvent {
}
