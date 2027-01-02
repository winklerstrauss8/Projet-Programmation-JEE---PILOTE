package iai.pilote.controllers;

import iai.pilote.dto.CollaborateurCreateRequest;
import iai.pilote.dto.CollaborateurResponse;
import iai.pilote.services.CollaborateurService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/collaborateurs")
public class CollaborateurController {

    private final CollaborateurService collaborateurService;

    public CollaborateurController(CollaborateurService collaborateurService) {
        this.collaborateurService = collaborateurService;
    }

    @PostMapping
    public ResponseEntity<CollaborateurResponse> creer(
            @Valid @RequestBody CollaborateurCreateRequest request) {

        CollaborateurResponse cree = collaborateurService.creerCollaborateur(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{matricule}")
                .buildAndExpand(cree.matricule())
                .toUri();

        return ResponseEntity.created(location).body(cree);
    }

    @GetMapping
    public ResponseEntity<List<CollaborateurResponse>> lister() {
        return ResponseEntity.ok(collaborateurService.listerTous());
    }

    @PostMapping("/{matricule}/desactivation")
    public ResponseEntity<Void> desactiver(@PathVariable String matricule) {
        collaborateurService.desactiverParMatricule(matricule);
        return ResponseEntity.noContent().build();
    }
}
