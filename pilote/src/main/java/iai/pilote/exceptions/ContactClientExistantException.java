package iai.pilote.exceptions;

import iai.pilote.exceptions.ContactClientExistantException;

public class ContactClientExistantException extends RuntimeException {

    public ContactClientExistantException(String email) {
        super("Un contact client existe dÃ©jÃ  avec l'adresse courriel : " + email);
    }
}