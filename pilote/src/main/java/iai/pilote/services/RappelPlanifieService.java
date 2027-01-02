package iai.pilote.services;

import iai.pilote.exceptions.NotificationDoublonException;
import iai.pilote.models.RoleGlobal;
import iai.pilote.models.TypeNotification;
import iai.pilote.models.Utilisateur;
import iai.pilote.repositories.UtilisateurRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class RappelPlanifieService {

    private static final Logger log = LoggerFactory.getLogger(RappelPlanifieService.class);

    private final JdbcTemplate jdbcTemplate;
    private final NotificationService notificationService;
    private final UtilisateurRepository utilisateurRepository;
    private final Clock clock;

    public RappelPlanifieService(
            JdbcTemplate jdbcTemplate,
            NotificationService notificationService,
            UtilisateurRepository utilisateurRepository,
            Clock clock) {
        this.jdbcTemplate = jdbcTemplate;
        this.notificationService = notificationService;
        this.utilisateurRepository = utilisateurRepository;
        this.clock = clock;
    }

    // Exécuté tous les jours à 08:00
    @Scheduled(cron = "0 0 8 * * *")
    public void verifierEcheancesEtJalons() {
        LocalDate aujourdhui = LocalDate.now(clock);
        LocalDate dansDeuxJours = aujourdhui.plusDays(2);

        // 1. Tâches arrivant à échéance dans 2 jours (RG20)
        try {
            List<Map<String, Object>> taches = jdbcTemplate.queryForList(
                    """
                    SELECT id_tache, titre, id_responsable
                    FROM tache
                    WHERE echeance = ?
                      AND id_responsable IS NOT NULL
                      AND statut NOT IN ('TERMINEE', 'ANNULEE')
                    """,
                    dansDeuxJours);

            for (Map<String, Object> t : taches) {
                Long idTache = ((Number) t.get("id_tache")).longValue();
                Long idResponsable = ((Number) t.get("id_responsable")).longValue();
                String titre = String.valueOf(t.get("titre"));
                String cleRappel = "RAPPEL_ECHEANCE:" + idTache + ":" + aujourdhui;

                envoyerSansDoublon(
                        idResponsable,
                        TypeNotification.RAPPEL_ECHEANCE,
                        "Échéance dans 2 jours : " + titre,
                        "La tâche \"" + titre + "\" arrive à échéance le " + dansDeuxJours + ".",
                        cleRappel);
            }
        } catch (Exception e) {
            log.debug("Table tache non encore disponible pour les rappels : {}", e.getMessage());
        }

        // 2. Jalons du jour non atteints -> notification au chef de projet (RG20)
        try {
            List<Map<String, Object>> jalons = jdbcTemplate.queryForList(
                    """
                    SELECT j.id_jalon, j.nom, mp.id_collaborateur AS id_chef
                    FROM jalon j
                    JOIN membre_projet mp ON mp.id_projet = j.id_projet
                    WHERE j.date_jalon = ?
                      AND j.statut = 'PREVU'
                      AND mp.role_projet = 'CHEF_DE_PROJET'
                      AND mp.date_retrait IS NULL
                    """,
                    aujourdhui);

            for (Map<String, Object> j : jalons) {
                Long idJalon = ((Number) j.get("id_jalon")).longValue();
                Long idChef = ((Number) j.get("id_chef")).longValue();
                String nomJalon = String.valueOf(j.get("nom"));
                String cleRappel = "RAPPEL_JALON:" + idJalon + ":" + aujourdhui;

                envoyerSansDoublon(
                        idChef,
                        TypeNotification.RAPPEL_JALON,
                        "Jalon attendu aujourd'hui : " + nomJalon,
                        "Le jalon \"" + nomJalon + "\" est prévu aujourd'hui (" + aujourdhui + ") et n'est pas encore atteint.",
                        cleRappel);
            }
        } catch (Exception e) {
            log.debug("Tables jalon/membre_projet non encore disponibles pour les rappels : {}", e.getMessage());
        }
    }

    // Exécuté chaque lundi à 07:00 (RG20)
    @Scheduled(cron = "0 0 7 * * MON")
    public void envoyerSyntheseHebdomadaireDirection() {
        LocalDate aujourdhui = LocalDate.now(clock);

        List<Utilisateur> directeurs = utilisateurRepository.findAll().stream()
                .filter(Utilisateur::isActif)
                .filter(u -> u.getRoleGlobal() == RoleGlobal.DIRECTION)
                .toList();

        for (Utilisateur directeur : directeurs) {
            String cleRappel = "SYNTHESE_HEBDO:" + directeur.getIdUtilisateur() + ":" + aujourdhui;
            envoyerSansDoublon(
                    directeur.getIdUtilisateur(),
                    TypeNotification.SYNTHESE_HEBDO,
                    "Synthèse hebdomadaire PILOTE — " + aujourdhui,
                    "Votre synthèse hebdomadaire de pilotage des projets est disponible sur le tableau de bord.",
                    cleRappel);
        }
    }

    private void envoyerSansDoublon(
            Long destinataireId,
            TypeNotification type,
            String titre,
            String message,
            String cleRappel) {
        try {
            notificationService.creerNotification(destinataireId, type, titre, message, cleRappel);
        } catch (NotificationDoublonException ignored) {
            // Rappel déjà envoyé pour cette clé (RG20)
        }
    }
}
