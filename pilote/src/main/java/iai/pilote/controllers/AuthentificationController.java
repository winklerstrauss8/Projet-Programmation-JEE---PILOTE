package iai.pilote.controllers;

import iai.pilote.services.AuthentificationService;

import iai.pilote.dto.LoginResponse;

import iai.pilote.dto.ChangementMotDePasseRequest;

import iai.pilote.controllers.AuthentificationController;

import iai.pilote.dto.LoginRequest;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthentificationController {

    private final AuthentificationService authentificationService;

    public AuthentificationController(
            AuthentificationService authentificationService) {
        this.authentificationService = authentificationService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> connecter(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = authentificationService.connecter(
                request.username(),
                request.motDePasse());

        return ResponseEntity.ok(response);
    }
    @PostMapping("/changer-mot-de-passe")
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
}