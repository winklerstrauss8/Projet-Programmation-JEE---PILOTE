package iai.pilote.moduletire;

public class NotificationDoublonException extends RuntimeException {

    public NotificationDoublonException(
            Long destinataireId,
            String cleRappel) {
        super("Notification déjà existante pour le destinataire "
                + destinataireId
                + " avec la clé de rappel "
                + cleRappel);
    }
}