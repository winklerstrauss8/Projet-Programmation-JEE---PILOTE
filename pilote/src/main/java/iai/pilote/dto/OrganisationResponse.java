package iai.pilote.dto;

import iai.pilote.dto.OrganisationResponse;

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