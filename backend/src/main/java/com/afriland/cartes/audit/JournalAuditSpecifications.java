package com.afriland.cartes.audit;

import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class JournalAuditSpecifications {

    private JournalAuditSpecifications() {
    }

    public static Specification<JournalAudit> acteurEgal(UUID acteurId) {
        return (root, query, cb) -> acteurId == null ? null : cb.equal(root.get("acteur").get("id"), acteurId);
    }

    public static Specification<JournalAudit> partenaireEgal(UUID partenaireId) {
        return (root, query, cb) -> partenaireId == null ? null : cb.equal(root.get("partenaireId"), partenaireId);
    }

    public static Specification<JournalAudit> entiteEgale(String entiteConcernee) {
        return (root, query, cb) -> (entiteConcernee == null || entiteConcernee.isBlank())
                ? null : cb.equal(cb.upper(root.get("entiteConcernee")), entiteConcernee.toUpperCase());
    }

    public static Specification<JournalAudit> periode(OffsetDateTime debut, OffsetDateTime fin) {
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
