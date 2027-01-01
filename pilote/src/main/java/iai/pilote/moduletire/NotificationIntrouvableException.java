package iai.pilote.moduletire;

public class NotificationIntrouvableException extends RuntimeException {

    public NotificationIntrouvableException(Long idNotification) {
        super("Notification introuvable : " + idNotification);
    }
}