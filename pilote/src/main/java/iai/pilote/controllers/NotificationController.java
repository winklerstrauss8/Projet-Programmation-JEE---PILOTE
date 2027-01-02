package iai.pilote.controllers;

import iai.pilote.dto.NotificationResponse;

import iai.pilote.controllers.NotificationController;

import iai.pilote.models.Notification;

import iai.pilote.dto.NotificationCreateRequest;

import iai.pilote.services.NotificationService;

import java.net.URI;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> creer(
            @Valid @RequestBody NotificationCreateRequest request) {

        Notification notification = notificationService.creerNotification(
                request.destinataireId(),
                request.type(),
                request.titre(),
                request.message(),
                request.cleRappel());

        NotificationResponse response = versResponse(notification);

        return ResponseEntity
                .created(URI.create("/api/v1/notifications/"
                        + notification.getIdNotification()))
                .body(response);
    }

    @PutMapping("/{id}/lecture")
    public ResponseEntity<NotificationResponse> marquerCommeLue(
            @PathVariable Long id) {

        Notification notification = notificationService.marquerCommeLue(id);

        return ResponseEntity.ok(versResponse(notification));
    }

    private NotificationResponse versResponse(Notification notification) {
        return new NotificationResponse(
                notification.getIdNotification(),
                notification.getDestinataireId(),
                notification.getType(),
                notification.getTitre(),
                notification.getMessage(),
                notification.getStatutLecture(),
                notification.getDateCreation(),
                notification.getDateLecture(),
                notification.getStatutEnvoi(),
                notification.getNbTentatives(),
                notification.getCleRappel());
    }
}