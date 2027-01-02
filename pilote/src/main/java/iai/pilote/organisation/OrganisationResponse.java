package iai.pilote.organisation;

import java.time.LocalDateTime;

public record OrganisationResponse(
        Long idOrganisation,
        String nom,
        String emailContact,
        String telephone,
        String adresse,
        boolean actif,
        LocalDateTime dateCreation) {
}