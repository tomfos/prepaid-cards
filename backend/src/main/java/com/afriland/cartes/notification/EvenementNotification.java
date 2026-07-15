package com.afriland.cartes.notification;

/**
 * Miroir de {@code EvenementNotification} du frontend (notification.model.ts).
 * Colonne TEXT libre en base (pas un enum Postgres natif) - liste
 * volontairement extensible sans migration (EF-NOT-03).
 */
public enum EvenementNotification {
    dossier_soumis,
    dossier_rejete,
    paiement_recu,
    recu_sara_a_verifier,
    carte_activee,
    commande_traitee,
    token_expiration,
    token_revoque,
    partenaire_suspendu,
    echec_rapatriement,
    message_manuel
}
