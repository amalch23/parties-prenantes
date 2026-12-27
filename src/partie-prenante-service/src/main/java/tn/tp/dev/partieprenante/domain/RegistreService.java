package tn.tp.dev.partieprenante.domain;

import org.springframework.stereotype.Service;

@Service
public class RegistreService {

    private final PartiePrenanteRepository repository;
    private final ProjetChecker projetChecker;

    public RegistreService(PartiePrenanteRepository repository, ProjetChecker projetChecker) {
        this.repository = repository;
        this.projetChecker = projetChecker;
    }

    public void verifierInscription(PartiePrenante partiePrenante) {
        if (repository.existsByProjetIdAndNomIgnoreCase(partiePrenante.getProjetId(), partiePrenante.getNom())) {
            throw new BusinessRuleException(partiePrenante.getNom() + " figure déjà dans le registre de ce projet");
        }
        verifierProjetActif(partiePrenante.getProjetId());
    }

    public void verifierProjetActif(String projetId) {
        if (!projetChecker.estActif(projetId)) {
            throw new BusinessRuleException("Projet inexistant ou clôturé : " + projetId);
        }
    }
}
