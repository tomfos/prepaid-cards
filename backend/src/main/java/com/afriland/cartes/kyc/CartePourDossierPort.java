package com.afriland.cartes.kyc;

import java.util.Optional;
import java.util.UUID;

/**
 * Port (inversion de dependance) permettant au module KYC d'afficher le PAN
 * masque dans le suivi public sans dependre directement du module Cartes -
 * c'est l'implementation (module carte) qui depend de cette interface,
 * jamais l'inverse. Evite une dependance de package circulaire (carte depend
 * deja de kyc pour DossierKyc).
 */
public interface CartePourDossierPort {

    Optional<CarteResumePourDossier> rechercherParDossier(UUID dossierId);
}
