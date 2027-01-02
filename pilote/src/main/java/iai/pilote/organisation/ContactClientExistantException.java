package iai.pilote.organisation;

public class ContactClientExistantException extends RuntimeException {

    public ContactClientExistantException(String email) {
        super("Un contact client existe déjà avec l'adresse courriel : " + email);
    }
}