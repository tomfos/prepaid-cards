package com.afriland.cartes.kyc.dto;

import com.afriland.cartes.kyc.CanalOrigine;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/** EF-KYC-01/04 : saisie d'identite du client + canal et partenaire d'origine (partie JSON du multipart). */
public record SoumettreDossierRequest(

        @NotBlank(message = "Le nom est obligatoire.")
        String nom,

        @NotBlank(message = "Le prenom est obligatoire.")
        String prenom,

        @NotBlank(message = "Le numero de CNI est obligatoire.")
        @Schema(example = "123456789")
        String numeroCni,

        @NotBlank(message = "Le telephone est obligatoire.")
        String telephone,

        @NotBlank(message = "L'email est obligatoire.")
        @Email(message = "L'email n'est pas valide.")
        String email,

        @NotNull(message = "Le partenaire d'origine est obligatoire.")
        UUID partenaireId,

        @NotNull(message = "Le canal d'origine est obligatoire.")
        CanalOrigine canalOrigine
) {
}
