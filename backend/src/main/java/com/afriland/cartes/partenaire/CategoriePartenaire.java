package com.afriland.cartes.partenaire;

/**
 * Categorie derivee du type (jamais persistee) - miroir de la fonction
 * {@code categoriePartenaire()} du frontend (partenaire.model.ts) :
 * EMF/FinTech -> externe (credential_api), Agence/Banque -> interne (auth AD).
 */
public enum CategoriePartenaire {
    externe,
    interne;

    public static CategoriePartenaire depuis(TypePartenaire type) {
        return (type == TypePartenaire.emf || type == TypePartenaire.fintech) ? externe : interne;
    }
}
