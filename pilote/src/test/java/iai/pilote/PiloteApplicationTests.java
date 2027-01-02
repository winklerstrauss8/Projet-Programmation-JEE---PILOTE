package iai.pilote;

import iai.pilote.repositories.CollaborateurRepository;
import iai.pilote.repositories.ContactClientRepository;
import iai.pilote.repositories.JournalAuditRepository;
import iai.pilote.repositories.NotificationRepository;
import iai.pilote.repositories.OrganisationRepository;
import iai.pilote.repositories.ProjetRepository;
import iai.pilote.repositories.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = {
        "security.jwt.secret=CleSecreteDeTestPourPiloteQuiFaitPlusDe32Caracteres2027!",
        "security.jwt.expiration-seconds=3600",
        "spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration,org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration"
})
@ActiveProfiles("test")
class PiloteApplicationTests {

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

    @Test
    void contextLoads() {
    }
}
