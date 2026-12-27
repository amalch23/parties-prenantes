package tn.tp.dev.notificationservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:test", "eureka.client.enabled=false",
        "spring.kafka.listener.auto-startup=false"})
class EventConsumerTest {

    @Autowired EventConsumer consumer;
    @Autowired NotificationRepository notifications;

    private String event(String eventId, String projet, String rest) {
        return """
                {"header":{"eventId":"%s","partiePrenanteId":"pp1","projetId":"%s"},%s}""".formatted(eventId, projet, rest);
    }

    @Test
    void unDoublonNeNotifiePasDeuxFois() throws Exception {
        String message = event("e1", "P1", "\"eventName\":\"ResistanceCritiqueDetectee\",\"nom\":\"Mme Trabelsi\"");
        consumer.receive(message);
        consumer.receive(message);
        assertThat(notifications.findByProjetIdOrderById("P1")).hasSize(1)
                .first().extracting(Notification::getRecipient).isEqualTo("CHEF_DE_PROJET");
    }

    @Test
    void laPartiePrenanteEstPrevenueASonAdresse() throws Exception {
        consumer.receive(event("e2", "P2", "\"eventName\":\"PartiePrenanteIdentifiee\",\"email\":\"ali@example.com\""));
        assertThat(notifications.findByProjetIdOrderById("P2")).extracting(Notification::getEmail)
                .containsExactly("ali@example.com");
    }
}
