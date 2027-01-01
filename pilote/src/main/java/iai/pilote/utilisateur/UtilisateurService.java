package iai.pilote.utilisateur;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Utilisateur creerUtilisateur(
            String username,
            String motDePasseProvisoire,
            String nom,
            String prenom,
            String email,
            RoleGlobal roleGlobal) {

        if (utilisateurRepository.existsByUsername(username)) {
            throw new UtilisateurExistantException(
                    "Le nom d'utilisateur existe déjà : " + username);
        }

        if (utilisateurRepository.existsByEmail(email)) {
            throw new UtilisateurExistantException(
                    "L'adresse courriel existe déjà : " + email);
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setUsername(username);
        utilisateur.setMotDePasseHash(
                passwordEncoder.encode(motDePasseProvisoire));
        utilisateur.setNom(nom);
        utilisateur.setPrenom(prenom);
        utilisateur.setEmail(email);
        utilisateur.setRoleGlobal(roleGlobal);
        utilisateur.setActif(true);
        utilisateur.setDoitChangerMotDePasse(true);

        return utilisateurRepository.save(utilisateur);
    }
}