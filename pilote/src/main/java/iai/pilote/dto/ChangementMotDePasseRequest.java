package iai.pilote.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangementMotDePasseRequest(
        @NotBlank String motDePasseActuel,

        @NotBlank
        @Size(min = 10, message = "Le mot de passe doit contenir au moins 10 caractères")
        @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d).+$",
                 message = "Le mot de passe doit contenir au moins une majuscule et un chiffre")
        String nouveauMotDePasse,

        @NotBlank String confirmationMotDePasse) {
}

