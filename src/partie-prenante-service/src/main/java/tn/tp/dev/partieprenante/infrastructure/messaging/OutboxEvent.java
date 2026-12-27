package tn.tp.dev.partieprenante.infrastructure.messaging;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "outbox")
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String messageKey;
    @Column(length = 4000)
    private String message;
    private Instant publishedAt;

    protected OutboxEvent() {
    }

    OutboxEvent(String messageKey, String message) {
        this.messageKey = messageKey;
        this.message = message;
    }

    void markPublished() {
        this.publishedAt = Instant.now();
    }

    public String getMessageKey() { return messageKey; }
    public String getMessage() { return message; }
    public Instant getPublishedAt() { return publishedAt; }
}
