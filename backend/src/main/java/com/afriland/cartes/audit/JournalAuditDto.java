package com.afriland.cartes.audit;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

/** Miroir de l'interface {@code JournalAudit} du frontend (audit.model.ts). */
public record JournalAuditDto(
        UUID id,
        UUID acteurId,
        String acteurNom,
        String acteurRole,
        String action,
        String entiteConcernee,
        OffsetDateTime horodatage,
        Map<String, Object> detail,
        UUID partenaireId
) {

    public static JournalAuditDto depuis(JournalAudit j, String acteurRoleResolu) {
        return new JournalAuditDto(
                j.getId(),
                j.getActeur().getId(),
                j.getActeur().getNom(),
                acteurRoleResolu,
                j.getAction(),
                j.getEntiteConcernee(),
                j.getHorodatage(),
                j.getDetail(),
                j.getPartenaireId());
    }
}
