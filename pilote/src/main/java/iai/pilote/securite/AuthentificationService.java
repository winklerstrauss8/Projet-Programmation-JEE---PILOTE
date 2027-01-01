package iai.pilote.securite;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import iai.pilote.utilisateur.Utilisateur;
import iai.pilote.utilisateur.UtilisateurRepository;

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
}