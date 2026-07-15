package com.afriland.cartes.notification.dto;

import com.afriland.cartes.notification.CanalNotification;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/** EF-NOT / §8 : "envoyer des notifications manuelles" (gestionnaire, admin). */
public record EnvoyerNotificationManuelleRequest(

        @NotNull(message = "Le destinataire est obligatoire.")
        UUID destinataireId,

        @NotNull(message = "Le canal est obligatoire.")
        CanalNotification canal,

        @NotBlank(message = "Le message est obligatoire.")
        String message
) {
}
