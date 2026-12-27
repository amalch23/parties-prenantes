package tn.tp.dev.partieprenante.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.Instant;
import java.util.UUID;

@Entity
public class Feedback {

    @Id
    private String id;
    private String partiePrenanteId;
    private String commentaire;
    private Instant donneLe;

    protected Feedback() {
    }

    Feedback(String partiePrenanteId, String commentaire) {
        if (commentaire == null || commentaire.isBlank()) {
            throw new BusinessRuleException("Un feedback a un commentaire");
        }
        this.id = UUID.randomUUID().toString();
        this.partiePrenanteId = partiePrenanteId;
        this.commentaire = commentaire;
        this.donneLe = Instant.now();
    }

    public String getId() { return id; }
    public String getPartiePrenanteId() { return partiePrenanteId; }
    public String getCommentaire() { return commentaire; }
    public Instant getDonneLe() { return donneLe; }
}
