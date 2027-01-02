package iai.pilote.dto;

import iai.pilote.dto.ChangementMotDePasseRequest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangementMotDePasseRequest(

        @NotBlank
        String motDePasseActuel,

        @NotBlank
        @Size(min = 8, max = 100)
        String nouveauMotDePasse,

        @NotBlank
        String confirmationMotDePasse) {
}