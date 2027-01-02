package iai.pilote.config;

import iai.pilote.models.JournalAudit;
import iai.pilote.models.Utilisateur;
import iai.pilote.repositories.JournalAuditRepository;
import iai.pilote.repositories.UtilisateurRepository;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;
import java.lang.reflect.Field;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Set;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class AuditEntityListener {

    private static final Set<String> CHAMPS_SENSIBLES = Set.of(
            "motDePasseHash", "password", "motDePasse", "motDePasseProvisoire");

    @PostPersist
    public void apresCreation(Object entity) {
        enregistrer("CREATION", entity, null, resumerSansSecret(entity));
    }

    @PostUpdate
    public void apresModification(Object entity) {
        enregistrer("MODIFICATION", entity, null, resumerSansSecret(entity));
    }

    @PostRemove
    public void apresSuppression(Object entity) {
        enregistrer("SUPPRESSION", entity, resumerSansSecret(entity), null);
    }

    private void enregistrer(String action, Object entity, String ancienneValeur, String nouvelleValeur) {
        if (entity instanceof JournalAudit) {
            return;
        }

        try {
            JournalAuditRepository auditRepo = BeanUtil.getBean(JournalAuditRepository.class);
            UtilisateurRepository userRepo = BeanUtil.getBean(UtilisateurRepository.class);
            Clock clock = BeanUtil.getBean(Clock.class);

            Long idObjet = extraireId(entity);
            if (idObjet == null) {
                return;
            }

            Long idAuteur = null;
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
                idAuteur = userRepo.findByUsername(auth.getName())
                        .map(Utilisateur::getIdUtilisateur)
                        .orElse(null);
            }

            JournalAudit entree = new JournalAudit();
            entree.setIdAuteur(idAuteur);
            entree.setDateHeure(LocalDateTime.now(clock));
            entree.setAction(action);
            entree.setTypeObjet(entity.getClass().getSimpleName().toUpperCase());
            entree.setIdObjet(idObjet);
            entree.setAncienneValeur(ancienneValeur);
            entree.setNouvelleValeur(nouvelleValeur);

            auditRepo.save(entree);
        } catch (Exception ignored) {
            // Ne jamais bloquer l'opération métier si le contexte Spring n'est pas initialisé (ex: tests unitaires isolés)
        }
    }

    private Long extraireId(Object entity) {
        Class<?> clazz = entity.getClass();
        while (clazz != null && clazz != Object.class) {
            for (Field field : clazz.getDeclaredFields()) {
                if (field.isAnnotationPresent(jakarta.persistence.Id.class)) {
                    field.setAccessible(true);
                    try {
                        Object val = field.get(entity);
                        return (val instanceof Number n) ? n.longValue() : null;
                    } catch (IllegalAccessException e) {
                        return null;
                    }
                }
            }
            clazz = clazz.getSuperclass();
        }
        return null;
    }

    private String resumerSansSecret(Object entity) {
        StringBuilder sb = new StringBuilder("{");
        Class<?> clazz = entity.getClass();
        boolean first = true;
        while (clazz != null && clazz != Object.class) {
            for (Field field : clazz.getDeclaredFields()) {
                if (CHAMPS_SENSIBLES.contains(field.getName())) {
                    continue;
                }
                field.setAccessible(true);
                try {
                    Object val = field.get(entity);
                    if (!first) sb.append(", ");
                    sb.append(field.getName()).append("=").append(val);
                    first = false;
                } catch (IllegalAccessException ignored) {
                }
            }
            clazz = clazz.getSuperclass();
        }
        sb.append("}");
        return sb.toString();
    }
}
