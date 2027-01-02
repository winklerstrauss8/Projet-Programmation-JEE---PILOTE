package iai.pilote.dto;

public record UtilisateurClientCreateRequest(
        String username,
        String motDePasseProvisoire,
        String nom,
        String prenom,
        String email,
        Long organisationId) {
}