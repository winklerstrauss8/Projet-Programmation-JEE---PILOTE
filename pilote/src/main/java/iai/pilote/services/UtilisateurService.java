package iai.pilote.services;

import iai.pilote.exceptions.OrganisationIntrouvableException;
import iai.pilote.exceptions.UtilisateurExistantException;
import iai.pilote.models.RoleGlobal;
import iai.pilote.models.Utilisateur;
import iai.pilote.repositories.OrganisationRepository;
import iai.pilote.repositories.UtilisateurRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final OrganisationRepository organisationRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(
            UtilisateurRepository utilisateurRepository,
            OrganisationRepository organisationRepository,
            PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.organisationRepository = organisationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Utilisateur creerUtilisateur(
            String username,
            String motDePasseProvisoire,
            String nom,
            String prenom,
            String email,
            RoleGlobal roleGlobal,
            Long organisationId) {

        if (roleGlobal == RoleGlobal.CLIENT && organisationId == null) {
            throw new IllegalArgumentException(
                    "Une organisation est obligatoire pour un compte CLIENT.");
        }

        if (organisationId != null
                && !organisationRepository.existsById(organisationId)) {
            throw new OrganisationIntrouvableException(organisationId);
        }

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
        utilisateur.setOrganisationId(organisationId);
        utilisateur.setActif(true);
        utilisateur.setDoitChangerMotDePasse(true);

        return utilisateurRepository.save(utilisateur);
    }
}