package iai.pilote.dto;

import iai.pilote.models.RoleGlobal;

public record UtilisateurClientResponse(
        String username,
        String nom,
        String prenom,
        String email,
        RoleGlobal roleGlobal,
        Long organisationId,
        boolean actif,
        boolean doitChangerMotDePasse) {
}