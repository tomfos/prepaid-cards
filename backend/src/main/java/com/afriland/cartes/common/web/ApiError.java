package com.afriland.cartes.common.web;

import java.time.OffsetDateTime;

public record ApiError(
        OffsetDateTime horodatage,
        int statut,
        String erreur,
        String message,
        String chemin
) {
}
