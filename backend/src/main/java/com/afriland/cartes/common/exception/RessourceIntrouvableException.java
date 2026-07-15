package com.afriland.cartes.common.exception;

/** Exception generique 404 reutilisable par tous les modules metier. */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
