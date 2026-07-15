package com.afriland.cartes.notification.dto;

/** Modification partielle (PATCH) : un champ absent (null) reste inchange. */
public record UpdateGabaritRequest(
        String sujet,
        String corps,
        Boolean actif
) {
}
