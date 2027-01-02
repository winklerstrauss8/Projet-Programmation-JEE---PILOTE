package iai.pilote.exceptions;

import iai.pilote.exceptions.IdentifiantsInvalidesException;

import iai.pilote.models.Utilisateur;

public class IdentifiantsInvalidesException extends RuntimeException {

    public IdentifiantsInvalidesException() {
        super("Nom d'utilisateur ou mot de passe incorrect.");
    }
}