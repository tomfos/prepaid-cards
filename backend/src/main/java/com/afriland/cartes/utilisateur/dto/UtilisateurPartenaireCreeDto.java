package com.afriland.cartes.utilisateur.dto;

/** Reponse d'invitation : mot de passe temporaire en clair, une seule fois. */
public record UtilisateurPartenaireCreeDto(UtilisateurPartenaireDto utilisateur, String motDePasseTemporaire) {
}
