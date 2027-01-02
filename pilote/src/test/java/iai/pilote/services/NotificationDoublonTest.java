package iai.pilote.services;

import iai.pilote.models.TypeNotification;

import iai.pilote.repositories.NotificationRepository;

import iai.pilote.models.Notification;

import iai.pilote.exceptions.NotificationDoublonException;

import iai.pilote.services.NotificationService;

import static org.junit.jupiter.api.Assertions.assertThrows;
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
class NotificationDoublonTest {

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
    void doitRefuserUneNotificationEnDouble() {
        when(notificationRepository.existsByDestinataireIdAndCleRappel(
                1L,
                "tache-1-assignee"))
                .thenReturn(true);

        assertThrows(
                NotificationDoublonException.class,
                () -> notificationService.creerNotification(
                        1L,
                        TypeNotification.TACHE_ASSIGNEE,
                        "Tâche assignée",
                        "Une tâche vous a été assignée.",
                        "tache-1-assignee"));
    }
}