package iai.pilote.exceptions;

import iai.pilote.exceptions.UtilisateurExistantException;

public class UtilisateurExistantException extends RuntimeException {

    public UtilisateurExistantException(String message) {
        super(message);
    }
}
