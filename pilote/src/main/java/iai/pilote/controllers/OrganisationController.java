package iai.pilote.controllers;

import iai.pilote.dto.OrganisationCreateRequest;
import iai.pilote.dto.OrganisationResponse;
import iai.pilote.models.Organisation;
import iai.pilote.services.OrganisationService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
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

    @GetMapping
    public ResponseEntity<List<OrganisationResponse>> lister(
            @AuthenticationPrincipal Jwt jwt) {

        String role = jwt.getClaimAsString("role");
        if ("CLIENT".equals(role)) {
            Long orgId = extraireOrganisationId(jwt);
            Organisation org = organisationService.lireOrganisation(orgId);
            return ResponseEntity.ok(List.of(versResponse(org)));
        }

        return ResponseEntity.ok(
                organisationService.listerOrganisations().stream()
                        .map(this::versResponse)
                        .toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrganisationResponse> lire(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        String role = jwt.getClaimAsString("role");
        if ("CLIENT".equals(role)) {
            Long orgId = extraireOrganisationId(jwt);
            if (!id.equals(orgId)) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Accès refusé : un client ne peut consulter que son organisation.");
            }
        }

        Organisation organisation = organisationService.lireOrganisation(id);
        return ResponseEntity.ok(versResponse(organisation));
    }

    private Long extraireOrganisationId(Jwt jwt) {
        Object claim = jwt.getClaims().get("organisationId");
        if (claim instanceof Number n) {
            return n.longValue();
        }
        if (claim instanceof String s) {
            try {
                return Long.valueOf(s);
            } catch (NumberFormatException ignored) {
            }
        }
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Aucune organisation rattachée à ce compte client.");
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

