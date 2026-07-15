package com.afriland.cartes.credential.dto;

import com.afriland.cartes.credential.EnvironnementCredential;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Generation manuelle d'un credential supplementaire (ex. environnement de test) par la banque. */
public record CreerCredentialRequest(

        @NotNull(message = "L'environnement est obligatoire.")
        EnvironnementCredential environnement,

        @Min(value = 1, message = "La duree de validite doit etre d'au moins 1 jour.")
        @Max(value = 3650, message = "La duree de validite ne peut pas depasser 10 ans.")
        Integer dureeValiditeJours
) {
}
