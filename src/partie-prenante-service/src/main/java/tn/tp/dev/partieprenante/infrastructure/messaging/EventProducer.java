package tn.tp.dev.partieprenante.infrastructure.messaging;

import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class EventProducer {

    private static final Logger log = LoggerFactory.getLogger(EventProducer.class);

    private final OutboxRepository repository;
    private final KafkaTemplate<String, String> kafka;

    public EventProducer(OutboxRepository repository, KafkaTemplate<String, String> kafka) {
        this.repository = repository;
        this.kafka = kafka;
    }

    @Scheduled(fixedDelay = 1000)
    public void publishPending() {
        for (OutboxEvent event : repository.findTop50ByPublishedAtIsNullOrderById()) {
            try {
                kafka.send(KafkaConfig.TOPIC, event.getMessageKey(), event.getMessage()).get(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                log.warn("Kafka indisponible, l'événement reste dans l'outbox : {}", e.getMessage());
                return;
            }
            event.markPublished();
            repository.save(event);
        }
    }
}
