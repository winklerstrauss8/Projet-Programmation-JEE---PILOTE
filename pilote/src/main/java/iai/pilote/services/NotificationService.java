package iai.pilote.services;

import iai.pilote.models.TypeNotification;

import iai.pilote.models.StatutEnvoi;

import iai.pilote.repositories.NotificationRepository;

import iai.pilote.models.Notification;

import iai.pilote.models.Notification;

import iai.pilote.models.StatutLecture;

import iai.pilote.exceptions.NotificationIntrouvableException;

import iai.pilote.exceptions.NotificationDoublonException;

import iai.pilote.services.NotificationService;

import iai.pilote.dto.NotificationCreeeEvent;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final Clock clock;
    private final ApplicationEventPublisher eventPublisher;

    public NotificationService(
            NotificationRepository notificationRepository,
            Clock clock,
            ApplicationEventPublisher eventPublisher) {
        this.notificationRepository = notificationRepository;
        this.clock = clock;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Notification creerNotification(
            Long destinataireId,
            TypeNotification type,
            String titre,
            String message,
            String cleRappel) {

        if (notificationRepository.existsByDestinataireIdAndCleRappel(
                destinataireId,
                cleRappel)) {
            throw new NotificationDoublonException(
                    destinataireId,
                    cleRappel);
        }

        Notification notification = new Notification();
        notification.setDestinataireId(destinataireId);
        notification.setType(type);
        notification.setTitre(titre);
        notification.setMessage(message);
        notification.setCleRappel(cleRappel);
        notification.setDateCreation(LocalDateTime.now(clock));
        notification.setStatutLecture(StatutLecture.NON_LUE);
        notification.setStatutEnvoi(StatutEnvoi.EN_ATTENTE);
        notification.setNbTentatives(0);

        Notification notificationEnregistree =
                notificationRepository.save(notification);
        eventPublisher.publishEvent(new NotificationCreeeEvent(
                notificationEnregistree.getIdNotification()));

        return notificationEnregistree;
    }

    @Transactional
    public Notification marquerCommeLue(Long idNotification) {
        Notification notification = notificationRepository.findById(idNotification)
                .orElseThrow(() -> new NotificationIntrouvableException(idNotification));

        if (notification.getStatutLecture() == StatutLecture.NON_LUE) {
            notification.setStatutLecture(StatutLecture.LUE);
            notification.setDateLecture(LocalDateTime.now(clock));
        }

        return notificationRepository.save(notification);
    }
}