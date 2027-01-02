package iai.pilote.security;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import iai.pilote.models.RoleGlobal;
import iai.pilote.models.Utilisateur;
import iai.pilote.repositories.CollaborateurRepository;
import iai.pilote.repositories.ContactClientRepository;
import iai.pilote.repositories.JournalAuditRepository;
import iai.pilote.repositories.NotificationRepository;
import iai.pilote.repositories.OrganisationRepository;
import iai.pilote.repositories.ProjetRepository;
import iai.pilote.repositories.UtilisateurRepository;
import iai.pilote.services.JwtService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(properties = {
        "security.jwt.secret=CleSecreteDeTestPourPiloteQuiFaitPlusDe32Caracteres2027!",
        "security.jwt.expiration-seconds=3600",
        "spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration,org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration"
})
@ActiveProfiles("test")
class SecuriteIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private UtilisateurRepository utilisateurRepository;

    @MockitoBean
    private CollaborateurRepository collaborateurRepository;

    @MockitoBean
    private OrganisationRepository organisationRepository;

    @MockitoBean
    private ContactClientRepository contactClientRepository;

    @MockitoBean
    private NotificationRepository notificationRepository;

    @MockitoBean
    private JournalAuditRepository journalAuditRepository;

    @MockitoBean
    private ProjetRepository projetRepository;

    @MockitoBean
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    private Utilisateur creerUtilisateur(
            Long id, String username, RoleGlobal role, boolean actif, boolean doitChangerMdp, Long orgId) {
        Utilisateur u = new Utilisateur();
        ReflectionTestUtils.setField(u, "idUtilisateur", id);
        u.setUsername(username);
        u.setRoleGlobal(role);
        u.setActif(actif);
        u.setDoitChangerMotDePasse(doitChangerMdp);
        u.setOrganisationId(orgId);
        return u;
    }

    @Test
    void compteDesactive_doitRetourner401_memeAvecJetonValide() throws Exception {
        Utilisateur desactive = creerUtilisateur(1L, "jean.desactive", RoleGlobal.COLLABORATEUR, false, false, null);
        String token = jwtService.genererToken(desactive);

        when(utilisateurRepository.findByUsername("jean.desactive")).thenReturn(Optional.of(desactive));

        mockMvc.perform(get("/api/v1/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changementMotDePasseObligatoire_bloqueRoutesMetierEn403_maisAutoriseMe() throws Exception {
        Utilisateur provisoire = creerUtilisateur(2L, "nouveau.collab", RoleGlobal.COLLABORATEUR, true, true, null);
        String token = jwtService.genererToken(provisoire);

        when(utilisateurRepository.findByUsername("nouveau.collab")).thenReturn(Optional.of(provisoire));

        mockMvc.perform(get("/api/v1/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/organisations")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void collaborateurNonDirection_doitRecevoir403_surCreationCollaborateur() throws Exception {
        Utilisateur collab = creerUtilisateur(3L, "paul.collab", RoleGlobal.COLLABORATEUR, true, false, null);
        String token = jwtService.genererToken(collab);

        when(utilisateurRepository.findByUsername("paul.collab")).thenReturn(Optional.of(collab));

        mockMvc.perform(post("/api/v1/collaborateurs")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"test\",\"nom\":\"Nom\",\"prenom\":\"Prenom\",\"email\":\"a@b.com\",\"motDePasseProvisoire\":\"Secret1234\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void clientAutreOrganisation_doitRecevoir403_surLectureOrganisation() throws Exception {
        Utilisateur clientOrg1 = creerUtilisateur(4L, "client.org1", RoleGlobal.CLIENT, true, false, 1L);
        String token = jwtService.genererToken(clientOrg1);

        when(utilisateurRepository.findByUsername("client.org1")).thenReturn(Optional.of(clientOrg1));

        mockMvc.perform(get("/api/v1/organisations/2")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }
}
