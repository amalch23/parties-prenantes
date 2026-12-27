package tn.tp.dev.partieprenante.application;

import java.util.List;
import java.util.Optional;

public interface LivrableContext {

    List<Livrable> lister(String projetId);

    Optional<Livrable> valider(String projetId, String livrableId, String partiePrenanteId);

    record Livrable(String id, String nom, boolean valide) {
    }
}
