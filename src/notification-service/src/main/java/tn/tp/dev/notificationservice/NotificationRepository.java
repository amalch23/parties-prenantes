package tn.tp.dev.notificationservice;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByProjetIdOrderById(String projetId);
}
