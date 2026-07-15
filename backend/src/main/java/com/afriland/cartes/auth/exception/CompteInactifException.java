package com.afriland.cartes.auth.exception;

/**
 * Identifiants corrects mais compte/partenaire desactive, suspendu ou
 * supprime. Contrairement a {@link InvalidCredentialsException}, le message
 * precis peut ici etre revele : l'appelant vient de prouver qu'il connait un
 * mot de passe valide, ce n'est plus une situation d'enumeration de comptes.
 */
public class CompteInactifException extends RuntimeException {

    public CompteInactifException(String message) {
        super(message);
    }
}
