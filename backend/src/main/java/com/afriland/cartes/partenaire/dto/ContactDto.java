package com.afriland.cartes.partenaire.dto;

/** Miroir de {@code ContactPartenaire} du frontend (partenaire.model.ts). */
public record ContactDto(
        String nomContact,
        String emailContact,
        String telephoneContact
) {
}
