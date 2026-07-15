package com.afriland.cartes.carte.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** EF-CRT-05 : le partenaire commande un lot de cartes (ex. 5000) pour lui-meme. */
public record CreateCommandeRequest(

        @NotNull(message = "La quantite est obligatoire.")
        @Min(value = 1, message = "La quantite doit etre d'au moins 1.")
        Integer quantite
) {
}
