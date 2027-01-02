package iai.pilote.organisation;

public class OrganisationIntrouvableException extends RuntimeException {

    public OrganisationIntrouvableException(Long idOrganisation) {
        super("Organisation introuvable : " + idOrganisation);
    }
}