package com.afriland.cartes.auth.dto;

import com.afriland.cartes.auth.Permission;
import com.afriland.cartes.auth.PermissionCatalog;
import com.afriland.cartes.auth.ProfilConnexion;
import com.afriland.cartes.partenaire.Partenaire;
import com.afriland.cartes.utilisateur.RoleUtilisateur;
import com.afriland.cartes.utilisateur.RoleUtilisateurPartenaire;
import com.afriland.cartes.utilisateur.UtilisateurInterne;
import com.afriland.cartes.utilisateur.UtilisateurPartenaire;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Miroir exact de l'interface {@code Session} du frontend
 * (core/models/auth.model.ts) - le contrat que /auth/login/* et /auth/me
 * doivent honorer pour que le frontend puisse brancher de vrais appels HTTP
 * sans changer la forme consommee par ses composants.
 */
public record SessionDto(
        ProfilConnexion profil,
        UUID acteurId,
        String nomAffiche,
        String emailOuIdentifiant,
        RoleUtilisateur role,
        UUID partenaireId,
        String partenaireNom,
        List<Permission> permissions,
        OffsetDateTime connecteLe
) {

    public static SessionDto pourEmploye(UtilisateurInterne utilisateur, OffsetDateTime connecteLe) {
        return new SessionDto(
                ProfilConnexion.utilisateur_interne,
                utilisateur.getId(),
                utilisateur.getIdentifiantAd(),
                utilisateur.getIdentifiantAd(),
                utilisateur.getRole(),
                null,
                null,
                PermissionCatalog.pourRoleInterne(utilisateur.getRole()),
                connecteLe);
    }

    public static SessionDto pourPartenaire(UtilisateurPartenaire utilisateur, Partenaire partenaire, OffsetDateTime connecteLe) {
        boolean estAdmin = utilisateur.getRole() == RoleUtilisateurPartenaire.partenaire_admin;
        return new SessionDto(
                estAdmin ? ProfilConnexion.partenaire_admin : ProfilConnexion.partenaire_operateur,
                utilisateur.getId(),
                utilisateur.getNom(),
                utilisateur.getEmail(),
                null,
                partenaire.getId(),
                partenaire.getRaisonSociale(),
                estAdmin ? PermissionCatalog.PARTENAIRE_ADMIN : PermissionCatalog.PARTENAIRE_OPERATEUR,
                connecteLe);
    }
}
