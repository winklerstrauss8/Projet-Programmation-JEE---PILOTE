package iai.pilote.services;

import iai.pilote.models.StatutEnvoi;

import iai.pilote.repositories.NotificationRepository;

import iai.pilote.services.NotificationEmailService;

import iai.pilote.models.Notification;

import iai.pilote.dto.NotificationCreeeEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import iai.pilote.models.Utilisateur;
import iai.pilote.repositories.UtilisateurRepository;

@Service
public class NotificationEmailService {

    private static final Logger logger =
            LoggerFactory.getLogger(NotificationEmailService.class);

    private final NotificationRepository notificationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final JavaMailSender mailSender;
    private final String adresseExpediteur;

    public NotificationEmailService(
            NotificationRepository notificationRepository,
            UtilisateurRepository utilisateurRepository,
            JavaMailSender mailSender,
            @Value("${spring.mail.username:}") String adresseExpediteur) {
        this.notificationRepository = notificationRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.mailSender = mailSender;
        this.adresseExpediteur = adresseExpediteur;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void envoyer(NotificationCreeeEvent event) {
        Notification notification = notificationRepository
                .findById(event.idNotification())
                .orElse(null);

        if (notification == null) {
            logger.warn(
                    "Notification {} introuvable pour l'envoi du courriel",
                    event.idNotification());
            return;
        }

        if (notification.getStatutEnvoi() != StatutEnvoi.EN_ATTENTE) {
            return;
        }

        notification.setNbTentatives(notification.getNbTentatives() + 1);

        Utilisateur destinataire = utilisateurRepository
                .findById(notification.getDestinataireId())
                .orElse(null);

        if (destinataire == null
                || destinataire.getEmail() == null
                || destinataire.getEmail().isBlank()) {
            notification.setStatutEnvoi(StatutEnvoi.ECHEC);
            notificationRepository.save(notification);
            logger.warn(
                    "Courriel non envoyÃ© : adresse absente pour la notification {}",
                    notification.getIdNotification());
            return;
        }

        SimpleMailMessage courriel = new SimpleMailMessage();
        if (adresseExpediteur != null && !adresseExpediteur.isBlank()) {
            courriel.setFrom(adresseExpediteur);
        }
        courriel.setTo(destinataire.getEmail());
        courriel.setSubject(notification.getTitre());
        courriel.setText(notification.getMessage());

        try {
            mailSender.send(courriel);
            notification.setStatutEnvoi(StatutEnvoi.ENVOYEE);
        } catch (MailException exception) {
            notification.setStatutEnvoi(StatutEnvoi.ECHEC);
            logger.warn(
                    "Ã‰chec de l'envoi du courriel pour la notification {}",
                    notification.getIdNotification(),
                    exception);
        }

        notificationRepository.save(notification);
    }
}