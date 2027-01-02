package iai.pilote.dto;

import iai.pilote.dto.ContactClientCreateRequest;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ContactClientCreateRequest(

        @NotNull
        @Positive
        Long organisationId,

        @NotBlank
        @Size(max = 100)
        String nom,

        @NotBlank
        @Size(max = 100)
        String prenom,

        @NotBlank
        @Email
        @Size(max = 180)
        String email,

        @Size(max = 30)
        String telephone,

        @Size(max = 100)
        String fonction) {
}