package iai.pilote.controllers;

import iai.pilote.services.ContactClientService;

import iai.pilote.controllers.ContactClientController;

import iai.pilote.dto.ContactClientResponse;

import iai.pilote.dto.ContactClientCreateRequest;

import iai.pilote.models.ContactClient;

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
@RequestMapping("/api/v1/contacts")
public class ContactClientController {

    private final ContactClientService contactClientService;

    public ContactClientController(ContactClientService contactClientService) {
        this.contactClientService = contactClientService;
    }

    @PostMapping
    public ResponseEntity<ContactClientResponse> creer(
            @Valid @RequestBody ContactClientCreateRequest request) {

        ContactClient contactClient = contactClientService.creerContactClient(
                request.organisationId(),
                request.nom(),
                request.prenom(),
                request.email(),
                request.telephone(),
                request.fonction());

        return ResponseEntity
                .created(URI.create("/api/v1/contacts/"
                        + contactClient.getIdContactClient()))
                .body(versResponse(contactClient));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactClientResponse> lire(
            @PathVariable Long id) {

        ContactClient contactClient = contactClientService.lireContactClient(id);

        return ResponseEntity.ok(versResponse(contactClient));
    }

    private ContactClientResponse versResponse(ContactClient contactClient) {
        return new ContactClientResponse(
                contactClient.getIdContactClient(),
                contactClient.getOrganisationId(),
                contactClient.getNom(),
                contactClient.getPrenom(),
                contactClient.getEmail(),
                contactClient.getTelephone(),
                contactClient.getFonction(),
                contactClient.isActif(),
                contactClient.getDateCreation());
    }
}