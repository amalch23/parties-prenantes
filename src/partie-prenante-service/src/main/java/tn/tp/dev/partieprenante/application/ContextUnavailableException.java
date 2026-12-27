package tn.tp.dev.partieprenante.application;

public class ContextUnavailableException extends RuntimeException {

    public ContextUnavailableException(String context, Throwable cause) {
        super("Le service " + context + " ne répond pas, réessayer plus tard", cause);
    }
}
