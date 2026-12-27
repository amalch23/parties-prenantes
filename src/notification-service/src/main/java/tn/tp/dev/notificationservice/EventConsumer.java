package tn.tp.dev.notificationservice;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class EventConsumer {

    private static final Logger log = LoggerFactory.getLogger(EventConsumer.class);
    private static final String CHEF = "CHEF_DE_PROJET";

    private final NotificationRepository notifications;
    private final ProcessedEventRepository processed;
    private final ObjectMapper mapper;
    private final String chefEmail;

    public EventConsumer(NotificationRepository notifications, ProcessedEventRepository processed,
                         ObjectMapper mapper, @Value("${notification.email-chef-projet}") String chefEmail) {
        this.notifications = notifications;
        this.processed = processed;
        this.mapper = mapper;
        this.chefEmail = chefEmail;
    }

    @KafkaListener(topics = "parties-prenantes-evenements")
    @Transactional
    public void receive(String message) throws JsonProcessingException {
        JsonNode event = mapper.readTree(message);
        JsonNode header = event.get("header");
        String eventId = header.get("eventId").asText();
        if (processed.existsById(eventId)) {
            log.info("Doublon ignoré : {}", eventId);
            return;
        }
        processed.save(new ProcessedEvent(eventId));

        String partiePrenanteId = header.get("partiePrenanteId").asText();
        String projetId = header.get("projetId").asText();
        switch (event.get("eventName").asText()) {
            case "PartiePrenanteIdentifiee" -> sendNotification(projetId, partiePrenanteId, event.get("email").asText(),
                    "Vous êtes inscrit(e) au registre des parties prenantes");
            case "ResistanceCritiqueDetectee" -> sendNotification(projetId, CHEF, chefEmail,
                    "Risque : " + event.get("nom").asText() + " est réfractaire avec un pouvoir élevé");
            case "FeedbackDonne" -> sendNotification(projetId, CHEF, chefEmail,
                    "Nouveau feedback : " + event.get("commentaire").asText());
            default -> log.info("Aucune notification pour {}", event.get("eventName").asText());
        }
    }

    private void sendNotification(String projetId, String recipient, String email, String text) {
        notifications.save(new Notification(projetId, recipient, email, text));
        log.info("Email simulé à {} : {}", email, text);
    }
}
