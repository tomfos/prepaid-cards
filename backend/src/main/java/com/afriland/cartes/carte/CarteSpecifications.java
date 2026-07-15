package com.afriland.cartes.carte;

import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class CarteSpecifications {

    private CarteSpecifications() {
    }

    public static Specification<Carte> partenaireEgal(UUID partenaireId) {
        return (root, query, cb) ->
                partenaireId == null ? null : cb.equal(root.get("commande").get("partenaire").get("id"), partenaireId);
    }

    public static Specification<Carte> commandeEgale(UUID commandeId) {
        return (root, query, cb) -> commandeId == null ? null : cb.equal(root.get("commande").get("id"), commandeId);
    }

    public static Specification<Carte> statutEgal(StatutCarte statut) {
        return (root, query, cb) -> statut == null ? null : cb.equal(root.get("statut"), statut);
    }
}
