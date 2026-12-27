package tn.tp.dev.partieprenante.domain.event;

import java.time.Instant;
import java.util.UUID;

public record EventHeader(String eventId, String partiePrenanteId, String projetId, Instant occurredAt) {

    public static EventHeader of(String partiePrenanteId, String projetId) {
        return new EventHeader(UUID.randomUUID().toString(), partiePrenanteId, projetId, Instant.now());
    }
}
