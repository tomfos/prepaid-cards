package com.afriland.cartes.utilisateur.dto;

import com.afriland.cartes.utilisateur.RoleUtilisateur;
import com.afriland.cartes.utilisateur.UtilisateurInterne;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Miroir de l'interface {@code UtilisateurInterne} du frontend (acteur.model.ts). */
public record UtilisateurInterneDto(
        UUID id,
        String nom,
        String identifiantAd,
        String email,
        RoleUtilisateur role,
        boolean actif,
        String agenceOuDirection,
        OffsetDateTime dateCreation,
        OffsetDateTime dernierAcces
) {

    public static UtilisateurInterneDto depuis(UtilisateurInterne u) {
        return new UtilisateurInterneDto(
                u.getId(),
                u.getActeur().getNom(),
                u.getIdentifiantAd(),
                u.getEmail(),
                u.getRole(),
                u.isActif(),
                u.getAgenceOuDirection(),
                u.getActeur().getCreeLe(),
                u.getDerniereConnexion());
    }
}
