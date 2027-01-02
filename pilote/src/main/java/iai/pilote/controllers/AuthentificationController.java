package iai.pilote.controllers;

import iai.pilote.dto.ChangementMotDePasseRequest;
import iai.pilote.dto.LoginRequest;
import iai.pilote.dto.LoginResponse;
import iai.pilote.dto.UtilisateurMeResponse;
import iai.pilote.services.AuthentificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class AuthentificationController {

    private final AuthentificationService authentificationService;

    public AuthentificationController(
            AuthentificationService authentificationService) {
        this.authentificationService = authentificationService;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<LoginResponse> connecter(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = authentificationService.connecter(
                request.username(),
                request.password());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/auth/password")
    public ResponseEntity<Void> changerMotDePasse(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChangementMotDePasseRequest request) {

        authentificationService.changerMotDePasse(
                jwt.getSubject(),
                request.motDePasseActuel(),
                request.nouveauMotDePasse(),
                request.confirmationMotDePasse());

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UtilisateurMeResponse> obtenirProfil(
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(
                authentificationService.obtenirProfil(jwt.getSubject()));
    }
}

