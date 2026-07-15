package com.afriland.cartes.kyc.dto;

import com.afriland.cartes.kyc.Client;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Miroir de l'interface {@code Client} du frontend (acteur.model.ts). */
public record ClientDto(
        UUID id,
        String nom,
        String prenom,
        String numeroCni,
        String telephone,
        String email,
        OffsetDateTime dateCreation
) {

    public static ClientDto depuis(Client c) {
        return new ClientDto(
                c.getId(),
                c.getActeur().getNom(),
                c.getPrenom(),
                c.getNumeroCni(),
                c.getTelephone(),
                c.getEmail(),
                c.getActeur().getCreeLe());
    }
}
