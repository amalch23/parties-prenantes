package tn.tp.dev.notificationservice;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationRepository repository;

    public NotificationController(NotificationRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Notification> consulter(@RequestParam String projetId) {
        return repository.findByProjetIdOrderById(projetId);
    }
}
