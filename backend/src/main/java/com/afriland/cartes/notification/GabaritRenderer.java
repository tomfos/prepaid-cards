package com.afriland.cartes.notification;

import java.util.Map;

/** Substitution simple de variables {{cle}} dans un gabarit (EF-NOT-04). */
public final class GabaritRenderer {

    private GabaritRenderer() {
    }

    public static String rendre(String modele, Map<String, String> variables) {
        String resultat = modele;
        for (Map.Entry<String, String> entree : variables.entrySet()) {
            resultat = resultat.replace("{{" + entree.getKey() + "}}", entree.getValue());
        }
        return resultat;
    }
}
