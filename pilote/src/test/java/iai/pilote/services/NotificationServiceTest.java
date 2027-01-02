package iai.pilote.services;

import iai.pilote.models.TypeNotification;

import iai.pilote.models.StatutEnvoi;

import iai.pilote.repositories.NotificationRepository;

import iai.pilote.models.Notification;

import iai.pilote.models.Notification;

import iai.pilote.models.StatutLecture;

import iai.pilote.services.NotificationService;

import iai.pilote.dto.NotificationCreeeEvent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.context.ApplicationEventPublisher;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(
                Instant.parse("2027-01-01T10:00:00Z"),
                ZoneOffset.UTC);

        notificationService = new NotificationService(
                notificationRepository,
                clock,
                eventPublisher);
    }

    @Test
    void doitCreerUneNotificationNonLueEnAttente() {
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Notification notification = notificationService.creerNotification(
                1L,
                TypeNotification.TACHE_ASSIGNEE,
                "Tâche assignée",
                "Une tâche vous a été assignée.",
                "tache-1-assignee");

        assertNotNull(notification);
        assertEquals(1L, notification.getDestinataireId());
        assertEquals(TypeNotification.TACHE_ASSIGNEE, notification.getType());
        assertEquals(StatutLecture.NON_LUE, notification.getStatutLecture());
        assertEquals(StatutEnvoi.EN_ATTENTE, notification.getStatutEnvoi());
        assertEquals(0, notification.getNbTentatives());
        verify(eventPublisher).publishEvent(any(NotificationCreeeEvent.class));
        assertEquals(
                Instant.parse("2027-01-01T10:00:00Z")
                        .atZone(ZoneOffset.UTC)
                        .toLocalDateTime(),
                notification.getDateCreation());
    }
}