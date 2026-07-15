package com.afriland.cartes.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginPartenaireRequest(

        @NotBlank(message = "L'email est obligatoire.")
        @Email(message = "L'email n'est pas valide.")
        @Schema(example = "admin@kolafintech.cm")
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire.")
        @Schema(example = "Password123!")
        String motDePasse
) {
}
