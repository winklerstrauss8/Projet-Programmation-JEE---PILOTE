package iai.pilote.moduletire;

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