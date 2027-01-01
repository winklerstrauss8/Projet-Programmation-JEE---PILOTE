package iai.pilote.moduletire;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final Clock clock;

    public NotificationService(
            NotificationRepository notificationRepository,
            Clock clock) {
        this.notificationRepository = notificationRepository;
        this.clock = clock;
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

        return notificationRepository.save(notification);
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