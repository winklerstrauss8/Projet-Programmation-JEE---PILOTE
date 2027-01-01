package iai.pilote.moduletire;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class NotificationControllerTest {

    @Mock
    private NotificationService notificationService;

    private NotificationController notificationController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        notificationController = new NotificationController(notificationService);
    }

    @Test
    void doitCreerUneNotificationAvecLeStatut201() {
        Notification notification = new Notification();
        notification.setDestinataireId(1L);
        notification.setType(TypeNotification.TACHE_ASSIGNEE);
        notification.setTitre("Tâche assignée");
        notification.setMessage("Une tâche vous a été assignée.");
        notification.setStatutLecture(StatutLecture.NON_LUE);
        notification.setStatutEnvoi(StatutEnvoi.EN_ATTENTE);
        notification.setNbTentatives(0);

        when(notificationService.creerNotification(
                1L,
                TypeNotification.TACHE_ASSIGNEE,
                "Tâche assignée",
                "Une tâche vous a été assignée.",
                "tache-1-assignee"))
                .thenReturn(notification);

        NotificationCreateRequest request = new NotificationCreateRequest(
                1L,
                TypeNotification.TACHE_ASSIGNEE,
                "Tâche assignée",
                "Une tâche vous a été assignée.",
                "tache-1-assignee");

        ResponseEntity<NotificationResponse> response =
                notificationController.creer(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(
                TypeNotification.TACHE_ASSIGNEE,
                response.getBody().type());
    }

    @Test
    void doitMarquerUneNotificationCommeLueAvecLeStatut200() {
        Notification notification = new Notification();
        notification.setDestinataireId(1L);
        notification.setType(TypeNotification.TACHE_ASSIGNEE);
        notification.setTitre("Tâche assignée");
        notification.setMessage("Une tâche vous a été assignée.");
        notification.setStatutLecture(StatutLecture.LUE);
        notification.setStatutEnvoi(StatutEnvoi.EN_ATTENTE);
        notification.setNbTentatives(0);

        when(notificationService.marquerCommeLue(10L))
                .thenReturn(notification);

        ResponseEntity<NotificationResponse> response =
                notificationController.marquerCommeLue(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(
                StatutLecture.LUE,
                response.getBody().statutLecture());
    }
}