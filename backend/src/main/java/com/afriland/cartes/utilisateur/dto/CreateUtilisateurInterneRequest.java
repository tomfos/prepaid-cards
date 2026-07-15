package com.afriland.cartes.utilisateur.dto;

import com.afriland.cartes.utilisateur.RoleUtilisateur;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** EF-ADM-02 : creation d'un employe Afriland (identifiant AD, role). */
public record CreateUtilisateurInterneRequest(

        @NotBlank(message = "Le nom est obligatoire.")
        String nom,

        @NotBlank(message = "L'identifiant Active Directory est obligatoire.")
        String identifiantAd,

        @NotBlank(message = "L'email est obligatoire.")
        @Email(message = "L'email n'est pas valide.")
        String email,

        @NotNull(message = "Le role est obligatoire.")
        RoleUtilisateur role,

        String agenceOuDirection
) {
}
