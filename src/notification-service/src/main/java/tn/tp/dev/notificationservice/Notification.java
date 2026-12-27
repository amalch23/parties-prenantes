package tn.tp.dev.notificationservice;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String projetId;
    private String recipient;
    private String email;
    @Column(length = 500)
    private String message;
    private Instant createdAt;

    protected Notification() {
    }

    public Notification(String projetId, String recipient, String email, String message) {
        this.projetId = projetId;
        this.recipient = recipient;
        this.email = email;
        this.message = message;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getProjetId() { return projetId; }
    public String getRecipient() { return recipient; }
    public String getEmail() { return email; }
    public String getMessage() { return message; }
    public Instant getCreatedAt() { return createdAt; }
}
