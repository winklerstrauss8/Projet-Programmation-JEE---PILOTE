package iai.pilote.exceptions;

import iai.pilote.models.Organisation;

import iai.pilote.exceptions.OrganisationIntrouvableException;

public class OrganisationIntrouvableException extends RuntimeException {

    public OrganisationIntrouvableException(Long idOrganisation) {
        super("Organisation introuvable : " + idOrganisation);
    }
}