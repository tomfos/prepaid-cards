package com.afriland.cartes.notification.dto;

import com.afriland.cartes.notification.CanalNotification;
import com.afriland.cartes.notification.EvenementNotification;
import com.afriland.cartes.notification.GabaritNotification;
import java.util.UUID;

/** Miroir de l'interface {@code GabaritNotification} du frontend (notification.model.ts). */
public record GabaritDto(
        UUID id,
        EvenementNotification evenement,
        CanalNotification canal,
        String sujet,
        String corps,
        boolean actif
) {

    public static GabaritDto depuis(GabaritNotification g) {
        return new GabaritDto(g.getId(), g.getEvenement(), g.getCanal(), g.getSujet(), g.getCorps(), g.isActif());
    }
}
