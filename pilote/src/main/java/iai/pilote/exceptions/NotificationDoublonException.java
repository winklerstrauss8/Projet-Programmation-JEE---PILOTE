package iai.pilote.exceptions;

import iai.pilote.models.Notification;

import iai.pilote.exceptions.NotificationDoublonException;

public class NotificationDoublonException extends RuntimeException {

    public NotificationDoublonException(
            Long destinataireId,
            String cleRappel) {
        super("Notification dÃ©jÃ  existante pour le destinataire "
                + destinataireId
                + " avec la clÃ© de rappel "
                + cleRappel);
    }
}