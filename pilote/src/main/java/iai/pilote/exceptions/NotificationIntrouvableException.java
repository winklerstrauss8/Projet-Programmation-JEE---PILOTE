package iai.pilote.exceptions;

import iai.pilote.models.Notification;

import iai.pilote.exceptions.NotificationIntrouvableException;

public class NotificationIntrouvableException extends RuntimeException {

    public NotificationIntrouvableException(Long idNotification) {
        super("Notification introuvable : " + idNotification);
    }
}