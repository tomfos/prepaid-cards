package com.afriland.cartes.utilisateur.dto;

import com.afriland.cartes.utilisateur.RoleUtilisateurPartenaire;
import jakarta.validation.constraints.NotNull;

public record ChangerRolePartenaireRequest(@NotNull(message = "Le role est obligatoire.") RoleUtilisateurPartenaire role) {
}
