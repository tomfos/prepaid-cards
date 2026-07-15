package com.afriland.cartes.transaction;

import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

/** Filtres combinables pour la liste paginee des transactions (GET /transactions), suivi temps reel (EF-TRX-02). */
public final class TransactionSpecifications {

    private TransactionSpecifications() {
    }

    public static Specification<TransactionFlux> partenaireEgal(UUID partenaireId) {
        return (root, query, cb) -> partenaireId == null ? null : cb.equal(root.get("partenaire").get("id"), partenaireId);
    }

    public static Specification<TransactionFlux> statutEgal(StatutTransaction statut) {
        return (root, query, cb) -> statut == null ? null : cb.equal(root.get("statut"), statut);
    }

    public static Specification<TransactionFlux> moyenEgal(MoyenPaiement moyen) {
        return (root, query, cb) -> moyen == null ? null : cb.equal(root.get("moyen"), moyen);
    }

    public static Specification<TransactionFlux> periode(OffsetDateTime debut, OffsetDateTime fin) {
        return (root, query, cb) -> {
            if (debut == null && fin == null) {
                return null;
            }
            if (debut != null && fin != null) {
                return cb.between(root.get("horodatage"), debut, fin);
            }
            return debut != null
                    ? cb.greaterThanOrEqualTo(root.get("horodatage"), debut)
                    : cb.lessThanOrEqualTo(root.get("horodatage"), fin);
        };
    }
}
