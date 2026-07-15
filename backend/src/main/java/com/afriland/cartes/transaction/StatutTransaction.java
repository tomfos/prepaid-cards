package com.afriland.cartes.transaction;

/**
 * Le schema stocke {@code transaction_flux.statut} en TEXT libre ("recu du
 * systeme de paiement externe, non interprete", selon le commentaire du
 * schema). En l'absence de toute integration reelle avec un systeme de
 * paiement externe (module Paiement volontairement abandonne - voir memoire
 * scope_decisions), on retient cote application les 3 valeurs deja utilisees
 * par le frontend, pour rester coherent avec les tableaux de bord attendus.
 */
public enum StatutTransaction {
    succes,
    en_attente,
    echec
}
