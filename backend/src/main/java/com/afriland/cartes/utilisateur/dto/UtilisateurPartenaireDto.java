package com.afriland.cartes.utilisateur.dto;

import com.afriland.cartes.utilisateur.RoleUtilisateurPartenaire;
import com.afriland.cartes.utilisateur.UtilisateurPartenaire;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Miroir de l'interface {@code UtilisateurPartenaire} du frontend (partenaire.model.ts). */
public record UtilisateurPartenaireDto(
        UUID id,
        UUID partenaireId,
        String nom,
        String email,
        RoleUtilisateurPartenaire role,
        boolean actif,
        OffsetDateTime dateInvitation,
        OffsetDateTime dernierAcces
) {

    public static UtilisateurPartenaireDto depuis(UtilisateurPartenaire u) {
        return new UtilisateurPartenaireDto(
                u.getId(),
                u.getPartenaire().getId(),
                u.getNom(),
                u.getEmail(),
                u.getRole(),
                u.isActif(),
                u.getDateInvitation(),
                u.getDernierAcces());
    }
}
