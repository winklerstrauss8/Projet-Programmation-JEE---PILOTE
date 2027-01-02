package iai.pilote.exceptions;

import iai.pilote.exceptions.ContactClientIntrouvableException;

public class ContactClientIntrouvableException extends RuntimeException {

    public ContactClientIntrouvableException(Long idContactClient) {
        super("Contact client introuvable : " + idContactClient);
    }
}