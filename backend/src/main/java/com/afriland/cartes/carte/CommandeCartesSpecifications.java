package com.afriland.cartes.carte;

import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class CommandeCartesSpecifications {

    private CommandeCartesSpecifications() {
    }

    public static Specification<CommandeCartes> partenaireEgal(UUID partenaireId) {
        return (root, query, cb) -> partenaireId == null ? null : cb.equal(root.get("partenaire").get("id"), partenaireId);
    }

    public static Specification<CommandeCartes> statutEgal(StatutCommande statut) {
        return (root, query, cb) -> statut == null ? null : cb.equal(root.get("statut"), statut);
    }
}
