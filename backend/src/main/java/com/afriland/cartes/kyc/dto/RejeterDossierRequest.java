package com.afriland.cartes.kyc.dto;

import jakarta.validation.constraints.NotBlank;

public record RejeterDossierRequest(
        @NotBlank(message = "Le motif de rejet est obligatoire (il sera communique au client).")
        String motif
) {
}
