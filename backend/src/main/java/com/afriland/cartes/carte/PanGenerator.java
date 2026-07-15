package com.afriland.cartes.carte;

import java.security.SecureRandom;

/**
 * Genere INDEPENDAMMENT le bloc 1 et le bloc 4 du PAN (EF-CRT-02). REGLE DE
 * SECURITE CRITIQUE (EF-CRT-03, PCI DSS) : les blocs 2 et 3 ne doivent JAMAIS
 * exister, ni en base, ni en journal, ni en cache, ni meme transitoirement en
 * memoire - ce generateur ne les calcule donc a AUCUN moment, meme pas pour
 * les jeter ensuite. Ne JAMAIS ajouter de methode qui assemblerait un PAN
 * complet a 16 chiffres dans ce projet.
 */
public final class PanGenerator {

    private static final SecureRandom ALEATOIRE = new SecureRandom();

    private PanGenerator() {
    }

    /** Un bloc = 4 chiffres, genere isolement de tout autre bloc. */
    public static String genererBloc() {
        return String.format("%04d", ALEATOIRE.nextInt(10_000));
    }
}
