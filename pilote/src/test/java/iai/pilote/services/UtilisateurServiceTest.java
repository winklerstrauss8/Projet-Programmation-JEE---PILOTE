package iai.pilote.services;

import iai.pilote.models.RoleGlobal;
import iai.pilote.models.Utilisateur;
import iai.pilote.repositories.OrganisationRepository;
import iai.pilote.repositories.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UtilisateurServiceTest {

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private OrganisationRepository organisationRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UtilisateurService utilisateurService;

    @BeforeEach
    void setUp() {
        utilisateurService = new UtilisateurService(
                utilisateurRepository,
                organisationRepository,
                passwordEncoder);
    }

    @Test
    void doitEncoderLeMotDePasseProvisoire() {
        when(utilisateurRepository.existsByUsername("josiane")).thenReturn(false);
        when(utilisateurRepository.existsByEmail("josiane@pilote.tg")).thenReturn(false);
        when(passwordEncoder.encode("MotDePasse123!")).thenReturn("HASH_BCRYPT");
        when(utilisateurRepository.save(any(Utilisateur.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Utilisateur utilisateur = utilisateurService.creerUtilisateur(
                "josiane",
                "MotDePasse123!",
                "BEDRA",
                "Josiane",
                "josiane@pilote.tg",
                RoleGlobal.COLLABORATEUR,
                null);

        assertEquals("HASH_BCRYPT", utilisateur.getMotDePasseHash());
        assertEquals(RoleGlobal.COLLABORATEUR, utilisateur.getRoleGlobal());
        assertTrue(utilisateur.isActif());
        assertTrue(utilisateur.isDoitChangerMotDePasse());
    }
}
