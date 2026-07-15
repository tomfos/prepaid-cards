package com.afriland.cartes.utilisateur.dto;

import com.afriland.cartes.utilisateur.RoleUtilisateurPartenaire;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InviterUtilisateurPartenaireRequest(

        @NotBlank(message = "Le nom est obligatoire.")
        String nom,

        @NotBlank(message = "L'email est obligatoire.")
        @Email(message = "L'email n'est pas valide.")
        String email,

        @NotNull(message = "Le role est obligatoire.")
        RoleUtilisateurPartenaire role
) {
}
