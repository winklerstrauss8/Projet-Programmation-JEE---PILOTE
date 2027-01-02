package iai.pilote.controllers;

import iai.pilote.dto.OrganisationCreateRequest;

import iai.pilote.controllers.OrganisationController;

import iai.pilote.models.Organisation;

import iai.pilote.services.OrganisationService;

import iai.pilote.dto.OrganisationResponse;

import java.net.URI;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/organisations")
public class OrganisationController {

    private final OrganisationService organisationService;

    public OrganisationController(OrganisationService organisationService) {
        this.organisationService = organisationService;
    }

    @PostMapping
    public ResponseEntity<OrganisationResponse> creer(
            @Valid @RequestBody OrganisationCreateRequest request) {

        Organisation organisation = organisationService.creerOrganisation(
                request.nom(),
                request.emailContact(),
                request.telephone(),
                request.adresse());

        return ResponseEntity
                .created(URI.create("/api/v1/organisations/"
                        + organisation.getIdOrganisation()))
                .body(versResponse(organisation));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrganisationResponse> lire(
            @PathVariable Long id) {

        Organisation organisation = organisationService.lireOrganisation(id);

        return ResponseEntity.ok(versResponse(organisation));
    }

    private OrganisationResponse versResponse(Organisation organisation) {
        return new OrganisationResponse(
                organisation.getIdOrganisation(),
                organisation.getNom(),
                organisation.getEmailContact(),
                organisation.getTelephone(),
                organisation.getAdresse(),
                organisation.isActif(),
                organisation.getDateCreation());
    }
}