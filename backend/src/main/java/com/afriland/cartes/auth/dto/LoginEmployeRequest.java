package com.afriland.cartes.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginEmployeRequest(

        @NotBlank(message = "L'identifiant Active Directory (ou l'email) est obligatoire.")
        @Schema(example = "a.tchoupo", description = "Identifiant Active Directory ou email professionnel")
        String identifiantAd,

        @NotBlank(message = "Le mot de passe est obligatoire.")
        @Schema(example = "Password123!")
        String motDePasse
) {
}
