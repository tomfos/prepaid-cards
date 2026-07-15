package com.afriland.cartes.credential.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** EF-TOK-03 : periode de recouvrement optionnelle (defaut applicatif si absente). */
public record RoterCredentialRequest(

        @Min(value = 0, message = "La periode de recouvrement ne peut pas etre negative.")
        @Max(value = 90, message = "La periode de recouvrement ne peut pas depasser 90 jours.")
        Integer periodeRecouvrementJours
) {
}
