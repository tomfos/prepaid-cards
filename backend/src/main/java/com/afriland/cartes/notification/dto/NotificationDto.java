package com.afriland.cartes.notification.dto;

import com.afriland.cartes.acteur.TypeActeur;
import com.afriland.cartes.notification.CanalNotification;
import com.afriland.cartes.notification.EvenementNotification;
import com.afriland.cartes.notification.Notification;
import com.afriland.cartes.notification.StatutEnvoiNotification;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Miroir de l'interface {@code Notification} du frontend (notification.model.ts). */
public record NotificationDto(
        UUID id,
        UUID destinataireId,
        TypeActeur destinataireType,
        String destinataireNom,
        CanalNotification canal,
        EvenementNotification evenement,
        String message,
        StatutEnvoiNotification statutEnvoi,
        OffsetDateTime horodatage,
        boolean lu
) {

    public static NotificationDto depuis(Notification n) {
        return new NotificationDto(
                n.getId(),
                n.getDestinataire().getId(),
                n.getDestinataire().getTypeActeur(),
                n.getDestinataire().getNom(),
                n.getCanal(),
                n.getEvenement(),
                n.getMessage(),
                n.getStatutEnvoi(),
                n.getHorodatage(),
                n.isLu());
    }
}
