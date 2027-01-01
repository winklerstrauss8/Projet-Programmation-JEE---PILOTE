package iai.pilote.securite;

public class IdentifiantsInvalidesException extends RuntimeException {

    public IdentifiantsInvalidesException() {
        super("Nom d'utilisateur ou mot de passe incorrect.");
    }
}