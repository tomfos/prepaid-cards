package com.afriland.cartes.partenaire;

import org.springframework.data.jpa.domain.Specification;

/** Filtres combinables pour la liste paginee des partenaires (GET /partenaires). */
public final class PartenaireSpecifications {

    private PartenaireSpecifications() {
    }

    public static Specification<Partenaire> statutEgal(StatutPartenaire statut) {
        return (root, query, cb) -> statut == null ? null : cb.equal(root.get("statut"), statut);
    }

    public static Specification<Partenaire> typeEgal(TypePartenaire type) {
        return (root, query, cb) -> type == null ? null : cb.equal(root.get("typePartenaire"), type);
    }

    /** Recherche libre sur la raison sociale ou le code de cloisonnement. */
    public static Specification<Partenaire> rechercheTexte(String recherche) {
        return (root, query, cb) -> {
            if (recherche == null || recherche.isBlank()) {
                return null;
            }
            String motif = "%" + recherche.trim().toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("raisonSociale")), motif),
                    cb.like(cb.lower(root.get("codePartenaire")), motif));
        };
    }
}
