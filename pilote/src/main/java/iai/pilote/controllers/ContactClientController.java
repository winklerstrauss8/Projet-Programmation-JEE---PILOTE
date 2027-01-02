package iai.pilote.controllers;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import iai.pilote.dto.ContactClientCreateRequest;
import iai.pilote.dto.ContactClientResponse;
import iai.pilote.models.ContactClient;
import iai.pilote.services.ContactClientService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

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
                .created(URI.create(
                        "/api/v1/contacts/" + contactClient.getIdContactClient()))
                .body(versResponse(contactClient));
    }

    @GetMapping
    public ResponseEntity<List<ContactClientResponse>> lister(
            @AuthenticationPrincipal Jwt jwt) {

        String role = jwt.getClaimAsString("role");
        List<ContactClient> contacts;

        if ("CLIENT".equals(role)) {
            Long organisationId = exigerOrganisationId(jwt);
            contacts = contactClientService.listerContactsParOrganisation(
                    organisationId);
        } else if ("DIRECTION".equals(role)
                || "COLLABORATEUR".equals(role)) {
            contacts = contactClientService.listerTousLesContacts();
        } else {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Rôle non autorisé à consulter les contacts.");
        }

        List<ContactClientResponse> response = contacts.stream()
                .map(this::versResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactClientResponse> lire(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        String role = jwt.getClaimAsString("role");
        ContactClient contactClient;

        if ("CLIENT".equals(role)) {
            Long organisationId = exigerOrganisationId(jwt);
            contactClient = contactClientService.lireContactClient(
                    id,
                    organisationId);
        } else if ("DIRECTION".equals(role)
                || "COLLABORATEUR".equals(role)) {
            contactClient = contactClientService.lireContactClient(id);
        } else {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Rôle non autorisé à consulter les contacts.");
        }

        return ResponseEntity.ok(versResponse(contactClient));
    }

    private Long exigerOrganisationId(Jwt jwt) {
        Object claim = jwt.getClaims().get("organisationId");

        if (claim instanceof Number nombre) {
            return nombre.longValue();
        }

        if (claim instanceof String texte) {
            try {
                return Long.valueOf(texte);
            } catch (NumberFormatException exception) {
                // Le jeton ne contient pas un identifiant d’organisation exploitable.
            }
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Le jeton du client ne contient pas d’organisation valide.");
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