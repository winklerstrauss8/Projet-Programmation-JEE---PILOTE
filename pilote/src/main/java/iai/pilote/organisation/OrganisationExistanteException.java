package iai.pilote.organisation;

public class OrganisationExistanteException extends RuntimeException {

    public OrganisationExistanteException(String nom) {
        super("Une organisation existe déjà avec le nom : " + nom);
    }
}