package iai.pilote.dto;

import iai.pilote.dto.OrganisationCreateRequest;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OrganisationCreateRequest(

        @NotBlank
        @Size(max = 150)
        String nom,

        @Email
        @Size(max = 180)
        String emailContact,

        @Size(max = 30)
        String telephone,

        @Size(max = 255)
        String adresse) {
}