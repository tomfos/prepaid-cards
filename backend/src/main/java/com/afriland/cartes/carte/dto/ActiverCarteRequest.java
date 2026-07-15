package com.afriland.cartes.carte.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/** EF-CRT-01 : activation par un agent habilite (interface type AgentPortal). */
public record ActiverCarteRequest(

        @NotNull(message = "La commande d'origine est obligatoire.")
        UUID commandeId,

        @NotNull(message = "Le dossier KYC concerne est obligatoire.")
        UUID dossierId,

        String referenceAgentExterne
) {
}
