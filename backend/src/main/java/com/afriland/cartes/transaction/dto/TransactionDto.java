package com.afriland.cartes.transaction.dto;

import com.afriland.cartes.transaction.MoyenPaiement;
import com.afriland.cartes.transaction.StatutTransaction;
import com.afriland.cartes.transaction.TransactionFlux;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Miroir de l'interface {@code Transaction} du frontend (paiement.model.ts). */
public record TransactionDto(
        UUID id,
        String reference,
        UUID partenaireId,
        UUID dossierId,
        String dossierReference,
        BigDecimal montant,
        MoyenPaiement moyen,
        StatutTransaction statut,
        OffsetDateTime horodatage
) {

    public static TransactionDto depuis(TransactionFlux t) {
        return new TransactionDto(
                t.getId(),
                t.getReference(),
                t.getPartenaire().getId(),
                t.getDossier().getId(),
                t.getDossier().getReference(),
                t.getMontant(),
                t.getMoyen(),
                t.getStatut(),
                t.getHorodatage());
    }
}
