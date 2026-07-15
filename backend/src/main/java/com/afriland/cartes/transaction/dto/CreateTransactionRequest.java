package com.afriland.cartes.transaction.dto;

import com.afriland.cartes.transaction.MoyenPaiement;
import com.afriland.cartes.transaction.StatutTransaction;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * EF-PAY-05 / EF-TRX-01 : enregistrement d'un flux rattache a un dossier KYC.
 * Le partenaire est deduit automatiquement du dossier (pas saisi ici) pour
 * garantir que transaction et dossier restent toujours du meme partenaire.
 */
public record CreateTransactionRequest(

        @NotBlank(message = "La reference est obligatoire.")
        String reference,

        @NotNull(message = "Le montant est obligatoire.")
        @DecimalMin(value = "0.0", message = "Le montant ne peut pas etre negatif.")
        BigDecimal montant,

        @NotNull(message = "Le moyen de paiement est obligatoire.")
        MoyenPaiement moyen,

        @NotNull(message = "Le statut est obligatoire.")
        StatutTransaction statut,

        @NotNull(message = "Le dossier KYC concerne est obligatoire.")
        UUID dossierId
) {
}
