package iai.pilote.services;

import iai.pilote.models.StatutEnvoi;

import iai.pilote.repositories.NotificationRepository;

import iai.pilote.services.NotificationEmailService;

import iai.pilote.models.Notification;

import iai.pilote.dto.NotificationCreeeEvent;

import java.util.Optional;

import iai.pilote.models.Utilisateur;
import iai.pilote.repositories.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationEmailServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private Notification notification;

    @Mock
    private Utilisateur destinataire;

    private NotificationEmailService notificationEmailService;

    @BeforeEach
    void initialiserService() {
        notificationEmailService = new NotificationEmailService(
                notificationRepository,
                utilisateurRepository,
                mailSender,
                "notifications@example.org");
    }

    @Test
    void doitEnvoyerLeCourrielEtMarquerLaNotificationCommeEnvoyee() {
        preparerNotification("josiane@example.org");
        preparerContenuCourriel();

        notificationEmailService.envoyer(new NotificationCreeeEvent(42L));

        ArgumentCaptor<SimpleMailMessage> courrielCapture =
                ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(courrielCapture.capture());

        SimpleMailMessage courriel = courrielCapture.getValue();
        assertEquals("notifications@example.org", courriel.getFrom());
        assertArrayEquals(
                new String[] {"josiane@example.org"},
                courriel.getTo());
        assertEquals("Rappel d'échéance", courriel.getSubject());
        assertEquals("Votre échéance approche.", courriel.getText());

        verify(notification).setNbTentatives(1);
        verify(notification).setStatutEnvoi(StatutEnvoi.ENVOYEE);
        verify(notificationRepository).save(notification);
    }

    @Test
    void doitMarquerLaNotificationEnEchecSiLeServeurRefuseLeCourriel() {
        preparerNotification("josiane@example.org");
        preparerContenuCourriel();
        doThrow(new MailSendException("SMTP indisponible"))
                .when(mailSender)
                .send(any(SimpleMailMessage.class));

        notificationEmailService.envoyer(new NotificationCreeeEvent(42L));

        verify(notification).setNbTentatives(1);
        verify(notification).setStatutEnvoi(StatutEnvoi.ECHEC);
        verify(notificationRepository).save(notification);
    }

    @Test
    void neDoitPasEnvoyerSiLeDestinataireNaPasDAdresseEmail() {
        preparerNotification("");

        notificationEmailService.envoyer(new NotificationCreeeEvent(42L));

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
        verify(notification).setNbTentatives(1);
        verify(notification).setStatutEnvoi(StatutEnvoi.ECHEC);
        verify(notificationRepository).save(notification);
    }

    private void preparerContenuCourriel() {
        when(notification.getTitre()).thenReturn("Rappel d'\u00e9ch\u00e9ance");
        when(notification.getMessage())
                .thenReturn("Votre \u00e9ch\u00e9ance approche.");
    }

    private void preparerNotification(String adresseEmail) {
        when(notificationRepository.findById(42L))
                .thenReturn(Optional.of(notification));
        when(notification.getStatutEnvoi())
                .thenReturn(StatutEnvoi.EN_ATTENTE);
        when(notification.getNbTentatives()).thenReturn(0);
        when(notification.getDestinataireId()).thenReturn(7L);
        when(utilisateurRepository.findById(7L))
                .thenReturn(Optional.of(destinataire));
        when(destinataire.getEmail()).thenReturn(adresseEmail);
    }
}