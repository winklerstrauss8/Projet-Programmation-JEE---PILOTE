package iai.pilote.controllers;

import iai.pilote.dto.UtilisateurClientCreateRequest;
import iai.pilote.dto.UtilisateurClientResponse;
import iai.pilote.exceptions.OrganisationIntrouvableException;
import iai.pilote.exceptions.UtilisateurExistantException;
import iai.pilote.models.RoleGlobal;
import iai.pilote.models.Utilisateur;
import iai.pilote.services.UtilisateurService;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/organisations/{id}/contacts")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @PostMapping
    public ResponseEntity<?> creerCompteClient(
            @PathVariable("id") Long organisationId,
            @RequestBody UtilisateurClientCreateRequest request) {

        if (request == null
                || estVide(request.username())
                || estVide(request.motDePasseProvisoire())
                || estVide(request.nom())
                || estVide(request.prenom())
                || estVide(request.email())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Tous les champs du contact client sont obligatoires."));
        }

        try {
            Utilisateur utilisateur = utilisateurService.creerUtilisateur(
                    request.username(),
                    request.motDePasseProvisoire(),
                    request.nom(),
                    request.prenom(),
                    request.email(),
                    RoleGlobal.CLIENT,
                    organisationId);

            UtilisateurClientResponse response = new UtilisateurClientResponse(
                    utilisateur.getUsername(),
                    utilisateur.getNom(),
                    utilisateur.getPrenom(),
                    utilisateur.getEmail(),
                    utilisateur.getRoleGlobal(),
                    utilisateur.getOrganisationId(),
                    utilisateur.isActif(),
                    utilisateur.isDoitChangerMotDePasse());

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (OrganisationIntrouvableException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", exception.getMessage()));

        } catch (UtilisateurExistantException exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", exception.getMessage()));

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", exception.getMessage()));
        }
    }

    private boolean estVide(String valeur) {
        return valeur == null || valeur.isBlank();
    }
}
