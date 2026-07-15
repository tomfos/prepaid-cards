package com.afriland.cartes.common.security;

import java.security.SecureRandom;

/**
 * Mot de passe temporaire genere a la creation d'un compte (employe ou
 * utilisateur partenaire), en attendant l'envoi par email (module
 * Notifications) et, pour les employes, le raccordement reel a l'AD
 * (EF-ADM-01). Revele UNE SEULE fois dans la reponse de creation - jamais
 * stocke en clair, jamais rejournalise.
 */
public final class GenerateurMotDePasse {

    private static final String CARACTERES = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789!@#$%";
    private static final int LONGUEUR = 16;
    private static final SecureRandom ALEATOIRE = new SecureRandom();

    private GenerateurMotDePasse() {
    }

    public static String genererMotDePasseTemporaire() {
        StringBuilder motDePasse = new StringBuilder(LONGUEUR);
        for (int i = 0; i < LONGUEUR; i++) {
            motDePasse.append(CARACTERES.charAt(ALEATOIRE.nextInt(CARACTERES.length())));
        }
        return motDePasse.toString();
    }
}
