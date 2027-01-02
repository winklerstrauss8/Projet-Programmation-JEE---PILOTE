package iai.pilote.dto;

import iai.pilote.models.Collaborateur;
import java.math.BigDecimal;

public record CollaborateurResponse(
        Long idUtilisateur,
        String matricule,
        String username,
        String nom,
        String prenom,
        String email,
        String poste,
        BigDecimal capaciteHebdo,
        String roleGlobal,
        boolean actif) {

    public static CollaborateurResponse fromEntity(Collaborateur c) {
        return new CollaborateurResponse(
                c.getIdUtilisateur(),
                c.getMatricule(),
                c.getUsername(),
                c.getNom(),
                c.getPrenom(),
                c.getEmail(),
                c.getPoste(),
                c.getCapaciteHebdo(),
                c.getRoleGlobal().name(),
                c.isActif());
    }
}
