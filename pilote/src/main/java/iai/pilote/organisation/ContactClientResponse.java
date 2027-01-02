package iai.pilote.organisation;

import java.time.LocalDateTime;

public record ContactClientResponse(
        Long idContactClient,
        Long organisationId,
        String nom,
        String prenom,
        String email,
        String telephone,
        String fonction,
        boolean actif,
        LocalDateTime dateCreation) {
}