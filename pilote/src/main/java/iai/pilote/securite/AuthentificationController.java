package iai.pilote.securite;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}