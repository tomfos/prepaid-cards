package com.afriland.cartes.utilisateur.dto;

/**
 * Reponse de creation : porte le mot de passe temporaire en clair une seule
 * fois (jamais restitue ensuite). L'envoi par email sera branche par le
 * module Notifications.
 */
public record UtilisateurInterneCreeDto(UtilisateurInterneDto utilisateur, String motDePasseTemporaire) {
}
