package com.afriland.cartes.auth.exception;

/**
 * Identifiant inconnu OU mot de passe incorrect - volontairement un seul et
 * meme message des deux cotes pour ne pas permettre a un attaquant d'enumerer
 * les comptes existants par tatonnement.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Identifiants invalides.");
    }
}
