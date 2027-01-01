package iai.pilote.moduletire;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long idNotification,
        Long destinataireId,
        TypeNotification type,
        String titre,
        String message,
        StatutLecture statutLecture,
        LocalDateTime dateCreation,
        LocalDateTime dateLecture,
        StatutEnvoi statutEnvoi,
        int nbTentatives,
        String cleRappel) {
}