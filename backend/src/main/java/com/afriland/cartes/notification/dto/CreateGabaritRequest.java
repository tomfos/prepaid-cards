package com.afriland.cartes.notification.dto;

import com.afriland.cartes.notification.CanalNotification;
import com.afriland.cartes.notification.EvenementNotification;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateGabaritRequest(

        @NotNull(message = "L'evenement est obligatoire.")
        EvenementNotification evenement,

        @NotNull(message = "Le canal est obligatoire.")
        CanalNotification canal,

        String sujet,

        @NotBlank(message = "Le corps du message est obligatoire.")
        String corps
) {
}
