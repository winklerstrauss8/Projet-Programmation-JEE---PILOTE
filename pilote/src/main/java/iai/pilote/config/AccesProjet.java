package iai.pilote.config;

import iai.pilote.models.RoleGlobal;
import iai.pilote.models.Utilisateur;
import iai.pilote.repositories.UtilisateurRepository;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("accesProjet")
public class AccesProjet {

    private final UtilisateurRepository utilisateurRepository;
    private final JdbcTemplate jdbcTemplate;

    public AccesProjet(UtilisateurRepository utilisateurRepository, JdbcTemplate jdbcTemplate) {
        this.utilisateurRepository = utilisateurRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean peutConsulterProjet(Authentication auth, String codeProjet) {
        Utilisateur u = chargerUtilisateurActif(auth);
        if (u == null) return false;

        if (u.getRoleGlobal() == RoleGlobal.DIRECTION) {
            return true;
        }

        if (u.getRoleGlobal() == RoleGlobal.CLIENT) {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM projet WHERE code = ? AND id_organisation = ?",
                    Integer.class, codeProjet, u.getOrganisationId());
            return count != null && count > 0;
        }

        Integer count = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*) FROM membre_projet mp
                JOIN projet p ON mp.id_projet = p.id_projet
                WHERE p.code = ? AND mp.id_collaborateur = ? AND mp.date_retrait IS NULL
                """,
                Integer.class, codeProjet, u.getIdUtilisateur());
        return count != null && count > 0;
    }

    public boolean estChefOuDirection(Authentication auth, String codeProjet) {
        Utilisateur u = chargerUtilisateurActif(auth);
        if (u == null) return false;

        if (u.getRoleGlobal() == RoleGlobal.DIRECTION) {
            return true;
        }

        if (u.getRoleGlobal() != RoleGlobal.COLLABORATEUR) {
            return false;
        }

        List<String> roles = jdbcTemplate.queryForList(
                """
                SELECT mp.role_projet FROM membre_projet mp
                JOIN projet p ON mp.id_projet = p.id_projet
                WHERE p.code = ? AND mp.id_collaborateur = ? AND mp.date_retrait IS NULL
                """,
                String.class, codeProjet, u.getIdUtilisateur());
        return roles.contains("CHEF_DE_PROJET");
    }

    public boolean peutModifierProjet(Authentication auth, String codeProjet) {
        Utilisateur u = chargerUtilisateurActif(auth);
        if (u == null) return false;

        if (u.getRoleGlobal() == RoleGlobal.DIRECTION) {
            return true;
        }

        if (u.getRoleGlobal() != RoleGlobal.COLLABORATEUR) {
            return false;
        }

        List<String> roles = jdbcTemplate.queryForList(
                """
                SELECT mp.role_projet FROM membre_projet mp
                JOIN projet p ON mp.id_projet = p.id_projet
                WHERE p.code = ? AND mp.id_collaborateur = ? AND mp.date_retrait IS NULL
                """,
                String.class, codeProjet, u.getIdUtilisateur());
        return roles.contains("CHEF_DE_PROJET") || roles.contains("MEMBRE");
    }

    private Utilisateur chargerUtilisateurActif(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        return utilisateurRepository.findByUsername(auth.getName())
                .filter(Utilisateur::isActif)
                .filter(u -> !u.isDoitChangerMotDePasse())
                .orElse(null);
    }
}
