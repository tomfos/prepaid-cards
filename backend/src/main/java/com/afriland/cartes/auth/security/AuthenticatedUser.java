package com.afriland.cartes.auth.security;

import com.afriland.cartes.auth.Permission;
import com.afriland.cartes.auth.ProfilConnexion;
import com.afriland.cartes.auth.dto.SessionDto;
import com.afriland.cartes.utilisateur.RoleUtilisateur;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

/**
 * Principal Spring Security porte par le contexte de securite apres
 * validation du JWT (voir {@link JwtAuthenticationFilter}). Sert de source a
 * /auth/me et, plus tard, aux verifications de cloisonnement partenaire dans
 * les controleurs metier.
 */
public record AuthenticatedUser(
        UUID acteurId,
        ProfilConnexion profil,
        String nomAffiche,
        String emailOuIdentifiant,
        RoleUtilisateur role,
        UUID partenaireId,
        String partenaireNom,
        List<Permission> permissions,
        Instant connecteLe
) {

    public SessionDto toSessionDto() {
        return new SessionDto(
                profil,
                acteurId,
                nomAffiche,
                emailOuIdentifiant,
                role,
                partenaireId,
                partenaireNom,
                permissions,
                connecteLe.atOffset(ZoneOffset.UTC));
    }

    public boolean estUnPartenaire() {
        return profil == ProfilConnexion.partenaire_admin || profil == ProfilConnexion.partenaire_operateur;
    }

    /**
     * UUID d'un veritable ACTEUR (table {@code acteur}) pour cet appelant :
     * son propre acteur pour un employe, celui de son entreprise pour un
     * partenaire (un compte {@code UtilisateurPartenaire} n'est PAS lui-meme
     * un acteur - voir memoire backend-architecture). A utiliser pour toute
     * FK vers {@code acteur(id)} : notifications, journal d'audit...
     */
    public UUID idActeurReel() {
        return estUnPartenaire() ? partenaireId : acteurId;
    }
}
