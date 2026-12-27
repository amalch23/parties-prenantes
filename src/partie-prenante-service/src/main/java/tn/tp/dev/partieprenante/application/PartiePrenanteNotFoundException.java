package tn.tp.dev.partieprenante.application;

public class PartiePrenanteNotFoundException extends RuntimeException {
    public PartiePrenanteNotFoundException(String id) {
        super("Partie prenante introuvable : " + id);
    }
}
