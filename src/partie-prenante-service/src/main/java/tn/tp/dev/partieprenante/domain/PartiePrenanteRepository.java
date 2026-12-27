package tn.tp.dev.partieprenante.domain;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartiePrenanteRepository extends JpaRepository<PartiePrenante, String> {

    List<PartiePrenante> findByProjetIdOrderByNom(String projetId);

    boolean existsByProjetIdAndNomIgnoreCase(String projetId, String nom);
}
