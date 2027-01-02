package iai.pilote.services;

import iai.pilote.repositories.NotificationRepository;

import iai.pilote.models.Notification;

import iai.pilote.models.StatutLecture;

import iai.pilote.services.NotificationService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.context.ApplicationEventPublisher;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationLectureTest {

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
    void doitMarquerUneNotificationCommeLue() {
        Notification notification = new Notification();
        notification.setStatutLecture(StatutLecture.NON_LUE);

        when(notificationRepository.findById(10L))
                .thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Notification resultat = notificationService.marquerCommeLue(10L);

        assertEquals(StatutLecture.LUE, resultat.getStatutLecture());
        assertEquals(
                Instant.parse("2027-01-01T10:00:00Z")
                        .atZone(ZoneOffset.UTC)
                        .toLocalDateTime(),
                resultat.getDateLecture());
    }
}