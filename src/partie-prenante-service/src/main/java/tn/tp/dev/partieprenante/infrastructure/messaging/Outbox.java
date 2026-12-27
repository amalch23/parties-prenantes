package tn.tp.dev.partieprenante.infrastructure.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Component;
import tn.tp.dev.partieprenante.domain.event.DomainEvent;

@Component
public class Outbox {

    private final OutboxRepository repository;
    private final ObjectMapper mapper;

    public Outbox(OutboxRepository repository, ObjectMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public void add(DomainEvent event) {
        ObjectNode json = mapper.valueToTree(event);
        json.put("eventName", event.eventName());
        try {
            repository.save(new OutboxEvent(event.header().partiePrenanteId(), mapper.writeValueAsString(json)));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }
}
