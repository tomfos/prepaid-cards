package com.afriland.cartes.partenaire.dto;

import com.afriland.cartes.partenaire.ModeIntegration;
import jakarta.validation.constraints.Email;

/**
 * Modification partielle (PATCH) : un champ absent (null) reste inchange.
 * Le type et le statut ne se modifient pas ici (le statut passe par les
 * actions dediees suspendre/reactiver/supprimer, cf. EF-PRT-01/05).
 */
public record UpdatePartenaireRequest(
        String raisonSociale,
        String contactNom,
        @Email(message = "L'email du contact n'est pas valide.") String contactEmail,
        String contactTelephone,
        ModeIntegration modeIntegration,
        String lienPlateforme,
        String logoUrl,
        String couleurMarque
) {
}
