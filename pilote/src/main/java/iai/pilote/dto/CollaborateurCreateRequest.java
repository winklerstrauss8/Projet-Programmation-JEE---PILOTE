package iai.pilote.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record CollaborateurCreateRequest(
        @NotBlank String matricule,
        @NotBlank String nom,
        @NotBlank String prenom,
        @NotBlank @Email String email,
        String poste,
        @DecimalMin("0.25") BigDecimal capaciteHebdo) {
}
