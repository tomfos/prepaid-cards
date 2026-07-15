package com.afriland.cartes.credential;

import java.security.SecureRandom;

/**
 * Genere App ID (identifiant public), secret et token (valeurs en clair,
 * jamais persistees telles quelles - seul un hash + un apercu masque le sont,
 * cf. V4__credential_api.sql et EF-TOK-02).
 */
public final class CredentialGenerator {

    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom ALEATOIRE = new SecureRandom();

    private CredentialGenerator() {
    }

    public static String genererAppId(String codePartenaire) {
        return codePartenaire.toLowerCase() + "-" + chaineAleatoire(6);
    }

    public static String prefixeSecret(EnvironnementCredential environnement) {
        return environnement == EnvironnementCredential.production ? "sk_live_" : "sk_test_";
    }

    public static String genererSecret(EnvironnementCredential environnement) {
        return prefixeSecret(environnement) + chaineAleatoire(32);
    }

    public static String prefixeToken(EnvironnementCredential environnement) {
        return environnement == EnvironnementCredential.production ? "tok_live_" : "tok_test_";
    }

    public static String genererToken(EnvironnementCredential environnement) {
        return prefixeToken(environnement) + chaineAleatoire(40);
    }

    /** Ex. construireApercu("sk_live_", "sk_live_abc...wxyz") -> "sk_live_••••••••wxyz". */
    public static String construireApercu(String prefixe, String valeurEnClair) {
        String derniers = valeurEnClair.substring(valeurEnClair.length() - 4);
        return prefixe + "••••••••" + derniers;
    }

    private static String chaineAleatoire(int longueur) {
        StringBuilder resultat = new StringBuilder(longueur);
        for (int i = 0; i < longueur; i++) {
            resultat.append(ALPHABET.charAt(ALEATOIRE.nextInt(ALPHABET.length())));
        }
        return resultat.toString();
    }
}
