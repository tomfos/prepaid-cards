package com.afriland.cartes.credential.dto;

import com.afriland.cartes.credential.CredentialApi;
import com.afriland.cartes.credential.EnvironnementCredential;
import com.afriland.cartes.credential.StatutCredential;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Miroir de l'interface {@code CredentialApi} du frontend (credential-api.model.ts) - secret/token toujours masques. */
public record CredentialApiDto(
        UUID id,
        UUID partenaireId,
        String appId,
        String secretApercu,
        String tokenApercu,
        LocalDate dateEmission,
        LocalDate dateExpiration,
        LocalDate dateRevocation,
        StatutCredential statut,
        OffsetDateTime derniereUtilisation,
        EnvironnementCredential environnement
) {

    public static CredentialApiDto depuis(CredentialApi c) {
        return new CredentialApiDto(
                c.getId(),
                c.getPartenaireExterne().getId(),
                c.getAppId(),
                c.getSecretApercu(),
                c.getTokenApercu(),
                c.getDateEmission(),
                c.getDateExpiration(),
                c.getDateRevocation(),
                c.getStatut(),
                c.getDerniereUtilisation(),
                c.getEnvironnement());
    }
}
