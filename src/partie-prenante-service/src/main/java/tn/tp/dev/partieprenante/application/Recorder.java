package tn.tp.dev.partieprenante.application;

import java.util.function.Function;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.tp.dev.partieprenante.domain.PartiePrenante;
import tn.tp.dev.partieprenante.domain.PartiePrenanteRepository;
import tn.tp.dev.partieprenante.infrastructure.messaging.Outbox;

@Component
public class Recorder {

    private final PartiePrenanteRepository repository;
    private final Outbox outbox;

    public Recorder(PartiePrenanteRepository repository, Outbox outbox) {
        this.repository = repository;
        this.outbox = outbox;
    }

    @Transactional
    public <T> T update(String id, Function<PartiePrenante, T> action) {
        PartiePrenante partiePrenante = repository.findById(id)
                .orElseThrow(() -> new PartiePrenanteNotFoundException(id));
        T result = action.apply(partiePrenante);
        save(partiePrenante);
        return result;
    }

    @Transactional
    public void save(PartiePrenante partiePrenante) {
        repository.save(partiePrenante);
        partiePrenante.pullEvents().forEach(outbox::add);
    }
}
