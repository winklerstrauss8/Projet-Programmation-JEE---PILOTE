package iai.pilote.dto;

import iai.pilote.models.TypeNotification;

import iai.pilote.dto.NotificationResponse;

import iai.pilote.models.StatutEnvoi;

import iai.pilote.models.Notification;

import iai.pilote.models.StatutLecture;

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