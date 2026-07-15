package com.afriland.cartes.partenaire.dto;

import com.afriland.cartes.partenaire.ModeIntegration;
import com.afriland.cartes.partenaire.TypePartenaire;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** EF-PRT-01 / EF-PRT-02 : creation (onboarding) d'un partenaire par la banque. */
public record CreatePartenaireRequest(

        @NotBlank(message = "La raison sociale est obligatoire.")
        @Schema(example = "Kola FinTech")
        String raisonSociale,

        @NotNull(message = "Le type de partenaire est obligatoire.")
        TypePartenaire type,

        @NotBlank(message = "Le nom du contact est obligatoire.")
        String contactNom,

        @NotBlank(message = "L'email du contact est obligatoire.")
        @Email(message = "L'email du contact n'est pas valide.")
        String contactEmail,

        @NotBlank(message = "Le telephone du contact est obligatoire.")
        String contactTelephone,

        @NotNull(message = "Le mode d'integration est obligatoire.")
        ModeIntegration modeIntegration,

        String logoUrl,

        @Schema(example = "#E30613", description = "Couleur de marque au format hexadecimal")
        String couleurMarque,

        @Schema(description = "Optionnel : genere automatiquement si le mode d'integration est cle_en_main")
        String lienPlateforme
) {
}
