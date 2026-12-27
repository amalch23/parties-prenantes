package tn.tp.dev.partieprenante.domain.event;

public interface DomainEvent {

    EventHeader header();

    default String eventName() {
        return getClass().getSimpleName();
    }
}
