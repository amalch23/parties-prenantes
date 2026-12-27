package tn.tp.dev.partieprenante.domain.vo;

public enum NiveauEngagement {
    NON_INFORME, REFRACTAIRE, NEUTRE, FAVORABLE, LEADER;

    public boolean estInferieurA(NiveauEngagement other) {
        return ordinal() < other.ordinal();
    }
}
