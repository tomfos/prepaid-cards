package com.afriland.cartes.utilisateur;

import org.springframework.data.jpa.domain.Specification;

/** Filtres combinables pour la liste paginee des employes (GET /utilisateurs-internes). */
public final class UtilisateurInterneSpecifications {

    private UtilisateurInterneSpecifications() {
    }

    public static Specification<UtilisateurInterne> roleEgal(RoleUtilisateur role) {
        return (root, query, cb) -> role == null ? null : cb.equal(root.get("role"), role);
    }

    public static Specification<UtilisateurInterne> actifEgal(Boolean actif) {
        return (root, query, cb) -> actif == null ? null : cb.equal(root.get("actif"), actif);
    }

    /** Recherche libre sur l'identifiant AD ou l'email. */
    public static Specification<UtilisateurInterne> rechercheTexte(String recherche) {
        return (root, query, cb) -> {
            if (recherche == null || recherche.isBlank()) {
                return null;
            }
            String motif = "%" + recherche.trim().toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("identifiantAd")), motif),
                    cb.like(cb.lower(root.get("email")), motif));
        };
    }
}
