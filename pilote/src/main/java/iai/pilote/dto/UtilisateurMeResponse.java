package iai.pilote.dto;

import iai.pilote.models.Utilisateur;

public record UtilisateurMeResponse(
        Long idUtilisateur,
        String username,
        String nom,
        String prenom,
        String email,
        String roleGlobal,
        boolean actif,
        boolean mustChangePassword) {

    public static UtilisateurMeResponse fromEntity(Utilisateur u) {
        return new UtilisateurMeResponse(
                u.getIdUtilisateur(),
                u.getUsername(),
                u.getNom(),
                u.getPrenom(),
                u.getEmail(),
                u.getRoleGlobal().name(),
                u.isActif(),
                u.isDoitChangerMotDePasse());
    }
}

