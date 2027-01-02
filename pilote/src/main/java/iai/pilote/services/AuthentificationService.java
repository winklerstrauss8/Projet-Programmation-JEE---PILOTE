package iai.pilote.services;

import iai.pilote.services.AuthentificationService;

import iai.pilote.dto.LoginResponse;
import iai.pilote.dto.UtilisateurMeResponse;


import iai.pilote.services.JwtService;

import iai.pilote.exceptions.IdentifiantsInvalidesException;

import iai.pilote.exceptions.MotDePasseInvalideException;

import iai.pilote.config.JwtProperties;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import iai.pilote.models.Utilisateur;
import iai.pilote.repositories.UtilisateurRepository;

@Service
public class AuthentificationService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    public AuthentificationService(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            JwtProperties jwtProperties) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
    }

    @Transactional(readOnly = true)
    public LoginResponse connecter(String username, String motDePasse) {
        Utilisateur utilisateur = utilisateurRepository
                .findByUsername(username)
                .orElseThrow(IdentifiantsInvalidesException::new);

        if (!utilisateur.isActif()
                || !passwordEncoder.matches(
                        motDePasse,
                        utilisateur.getMotDePasseHash())) {
            throw new IdentifiantsInvalidesException();
        }

        String token = jwtService.genererToken(utilisateur);

        return new LoginResponse(
                token,
                "Bearer",
                jwtProperties.getExpirationSeconds(),
                utilisateur.getUsername(),
                utilisateur.getRoleGlobal().name(),
                utilisateur.isDoitChangerMotDePasse());
    }
        @Transactional(readOnly = true)
    public UtilisateurMeResponse obtenirProfil(String username) {
        Utilisateur utilisateur = utilisateurRepository
                .findByUsername(username)
                .orElseThrow(IdentifiantsInvalidesException::new);

        return UtilisateurMeResponse.fromEntity(utilisateur);
    }


    @Transactional
    public void changerMotDePasse(
            String username,
            String motDePasseActuel,
            String nouveauMotDePasse,
            String confirmationMotDePasse) {

        Utilisateur utilisateur = utilisateurRepository
                .findByUsername(username)
                .orElseThrow(IdentifiantsInvalidesException::new);

        if (!utilisateur.isActif()
                || !passwordEncoder.matches(
                        motDePasseActuel,
                        utilisateur.getMotDePasseHash())) {
            throw new IdentifiantsInvalidesException();
        }

        if (!nouveauMotDePasse.equals(confirmationMotDePasse)) {
            throw new MotDePasseInvalideException(
                    "La confirmation ne correspond pas au nouveau mot de passe.");
        }

        if (passwordEncoder.matches(
                nouveauMotDePasse,
                utilisateur.getMotDePasseHash())) {
            throw new MotDePasseInvalideException(
                    "Le nouveau mot de passe doit Ãªtre diffÃ©rent de l'ancien.");
        }

        utilisateur.setMotDePasseHash(
                passwordEncoder.encode(nouveauMotDePasse));
        utilisateur.setDoitChangerMotDePasse(false);

        utilisateurRepository.save(utilisateur);
    }
}