package com.afriland.cartes.kyc.dto;

import com.afriland.cartes.kyc.DossierKycHistorique;
import com.afriland.cartes.kyc.StatutDossier;
import java.time.OffsetDateTime;

/** Miroir de l'interface {@code EtapeHistoriqueDossier} du frontend (kyc.model.ts). */
public record EtapeHistoriqueDto(StatutDossier statut, OffsetDateTime horodatage, String auteur) {

    public static EtapeHistoriqueDto depuis(DossierKycHistorique h) {
        return new EtapeHistoriqueDto(h.getStatut(), h.getHorodatage(), h.getAuteur());
    }
}
