package iai.pilote.organisation;

public class ContactClientIntrouvableException extends RuntimeException {

    public ContactClientIntrouvableException(Long idContactClient) {
        super("Contact client introuvable : " + idContactClient);
    }
}