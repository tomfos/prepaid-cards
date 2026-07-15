package com.afriland.cartes.utilisateur.dto;

import com.afriland.cartes.utilisateur.RoleUtilisateur;
import jakarta.validation.constraints.NotNull;

public record ChangerRoleRequest(@NotNull(message = "Le role est obligatoire.") RoleUtilisateur role) {
}
