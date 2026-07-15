package com.afriland.cartes.partenaire.dto;

import com.afriland.cartes.credential.dto.CredentialApiCreeDto;

/**
 * Reponse de creation d'un partenaire : inclut le premier credential API
 * genere automatiquement (EF-PRT-02) si le partenaire est de categorie
 * externe (EMF/FinTech) - {@code null} pour un partenaire interne (Agence/Banque).
 */
public record PartenaireCreeDto(PartenaireDto partenaire, CredentialApiCreeDto credentialInitial) {
}
