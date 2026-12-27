package tn.tp.dev.partieprenante.domain;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {

    List<Feedback> findByPartiePrenanteIdOrderByDonneLe(String partiePrenanteId);
}
