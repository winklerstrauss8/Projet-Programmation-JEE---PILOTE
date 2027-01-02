package iai.pilote.services;

import iai.pilote.dto.CollaborateurCreateRequest;
import iai.pilote.dto.CollaborateurResponse;
import iai.pilote.models.Collaborateur;
import iai.pilote.models.RoleGlobal;
import iai.pilote.repositories.CollaborateurRepository;
import iai.pilote.repositories.UtilisateurRepository;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CollaborateurService {

    private static final Logger log = LoggerFactory.getLogger(CollaborateurService.class);
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";

    private final CollaborateurRepository collaborateurRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public CollaborateurService(
            CollaborateurRepository collaborateurRepository,
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder) {
        this.collaborateurRepository = collaborateurRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CollaborateurResponse creerCollaborateur(CollaborateurCreateRequest req) {
        if (collaborateurRepository.existsByMatricule(req.matricule())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Matricule déjà utilisé");
        }
        if (utilisateurRepository.existsByEmail(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email déjà utilisé");
        }

        String baseUsername = req.email().substring(0, req.email().indexOf('@')).toLowerCase();
        String username = baseUsername;
        int suffix = 1;
        while (utilisateurRepository.existsByUsername(username)) {
            username = baseUsername + suffix++;
        }

        String motDePasseProvisoire = genererMotDePasseProvisoire();

        Collaborateur collab = new Collaborateur();
        collab.setMatricule(req.matricule());
        collab.setUsername(username);
        collab.setNom(req.nom());
        collab.setPrenom(req.prenom());
        collab.setEmail(req.email());
        collab.setPoste(req.poste());
        collab.setCapaciteHebdo(req.capaciteHebdo() != null ? req.capaciteHebdo() : BigDecimal.valueOf(40));
        collab.setRoleGlobal(RoleGlobal.COLLABORATEUR);
        collab.setActif(true);
        collab.setDoitChangerMotDePasse(true);
        collab.setMotDePasseHash(passwordEncoder.encode(motDePasseProvisoire));

        Collaborateur sauvegarde = collaborateurRepository.save(collab);
        log.info("Compte collaborateur créé [matricule={}, username={}] - Mot de passe provisoire : {}",
                sauvegarde.getMatricule(), sauvegarde.getUsername(), motDePasseProvisoire);

        return CollaborateurResponse.fromEntity(sauvegarde);
    }

    @Transactional(readOnly = true)
    public List<CollaborateurResponse> listerTous() {
        return collaborateurRepository.findAll().stream()
                .map(CollaborateurResponse::fromEntity)
                .toList();
    }

    @Transactional
    public void desactiverParMatricule(String matricule) {
        Collaborateur collab = collaborateurRepository.findByMatricule(matricule)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Collaborateur introuvable"));

        collab.setActif(false);
        collaborateurRepository.save(collab);
    }

    private String genererMotDePasseProvisoire() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder("Pilote1");
        for (int i = 0; i < 6; i++) {
            sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
}
