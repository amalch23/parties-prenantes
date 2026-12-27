package tn.tp.dev.partieprenante.application;

import java.util.List;

public interface PlanningContext {

    Avancement avancement(String projetId);

    record Avancement(int pourcentage, List<Jalon> jalons) {
    }

    record Jalon(String nom, String date, boolean atteint) {
    }
}
