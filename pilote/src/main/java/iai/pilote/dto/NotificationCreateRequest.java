package iai.pilote.dto;

import iai.pilote.models.TypeNotification;

import iai.pilote.dto.NotificationCreateRequest;

import iai.pilote.models.Notification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record NotificationCreateRequest(
        @NotNull
        @Positive
        Long destinataireId,

        @NotNull
        TypeNotification type,

        @NotBlank
        String titre,

        @NotBlank
        String message,

        @NotBlank
        String cleRappel) {
}