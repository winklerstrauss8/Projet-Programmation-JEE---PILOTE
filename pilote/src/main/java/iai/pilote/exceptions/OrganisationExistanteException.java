package iai.pilote.exceptions;

import iai.pilote.exceptions.OrganisationExistanteException;

import iai.pilote.models.Organisation;

public class OrganisationExistanteException extends RuntimeException {

    public OrganisationExistanteException(String nom) {
        super("Une organisation existe dÃ©jÃ  avec le nom : " + nom);
    }
}