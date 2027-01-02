package iai.pilote.services;

import iai.pilote.services.AuthentificationService;

import iai.pilote.dto.LoginResponse;

import iai.pilote.services.JwtService;

import iai.pilote.exceptions.IdentifiantsInvalidesException;

import iai.pilote.config.JwtProperties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import iai.pilote.models.RoleGlobal;
import iai.pilote.models.Utilisateur;
import iai.pilote.repositories.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class AuthentificationServiceTest {

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private JwtProperties jwtProperties;
    private AuthentificationService authentificationService;

    @BeforeEach
    void setUp() {
        jwtProperties = new JwtProperties();
        jwtProperties.setExpirationSeconds(3600);

        authentificationService = new AuthentificationService(
                utilisateurRepository,
                passwordEncoder,
                jwtService,
                jwtProperties);
    }

    @Test
    void doitRetournerUnJetonPourUnUtilisateurValide() {
        Utilisateur utilisateur = mock(Utilisateur.class);
        when(utilisateur.getUsername()).thenReturn("josiane");
        when(utilisateur.getMotDePasseHash()).thenReturn("HASH_BCRYPT");
        when(utilisateur.getRoleGlobal()).thenReturn(RoleGlobal.COLLABORATEUR);
        when(utilisateur.isActif()).thenReturn(true);
        when(utilisateur.isDoitChangerMotDePasse()).thenReturn(true);

        when(utilisateurRepository.findByUsername("josiane"))
                .thenReturn(Optional.of(utilisateur));
        when(passwordEncoder.matches(
                "MotDePasse123!",
                "HASH_BCRYPT"))
                .thenReturn(true);
        when(jwtService.genererToken(utilisateur))
                .thenReturn("TOKEN_JWT");

        LoginResponse response = authentificationService.connecter(
                "josiane",
                "MotDePasse123!");

        assertEquals("TOKEN_JWT", response.accessToken());
        assertEquals("Bearer", response.type());
        assertEquals(3600, response.expiresIn());
        assertEquals("josiane", response.username());
        assertEquals("COLLABORATEUR", response.role());
        assertTrue(response.mustChangePassword());
    }

    @Test
    void doitRefuserUnMotDePasseIncorrect() {
        Utilisateur utilisateur = mock(Utilisateur.class);
        when(utilisateur.getMotDePasseHash()).thenReturn("HASH_BCRYPT");
        when(utilisateur.isActif()).thenReturn(true);

        when(utilisateurRepository.findByUsername("josiane"))
                .thenReturn(Optional.of(utilisateur));
        when(passwordEncoder.matches(anyString(), anyString()))
                .thenReturn(false);

        assertThrows(
                IdentifiantsInvalidesException.class,
                () -> authentificationService.connecter(
                        "josiane",
                        "MauvaisMotDePasse"));
    }
}