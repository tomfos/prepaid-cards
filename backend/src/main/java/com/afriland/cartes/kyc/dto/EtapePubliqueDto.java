package com.afriland.cartes.kyc.dto;

import com.afriland.cartes.kyc.StatutDossier;
import java.time.OffsetDateTime;

/** Etape d'historique sans nom d'auteur - version exposee publiquement (suivi de dossier, sans authentification). */
public record EtapePubliqueDto(StatutDossier statut, OffsetDateTime horodatage) {
}
