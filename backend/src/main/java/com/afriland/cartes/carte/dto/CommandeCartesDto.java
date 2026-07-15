package com.afriland.cartes.carte.dto;

import com.afriland.cartes.carte.CommandeCartes;
import com.afriland.cartes.carte.StatutCommande;
import java.time.LocalDate;
import java.util.UUID;

/** Miroir de l'interface {@code CommandeCartes} du frontend (partenaire.model.ts). */
public record CommandeCartesDto(
        UUID id,
        UUID partenaireId,
        Integer quantite,
        LocalDate dateCommande,
        StatutCommande statut,
        long quantiteVendue,
        long quantiteActivee
) {

    public static CommandeCartesDto depuis(CommandeCartes c, long quantiteVendue, long quantiteActivee) {
        return new CommandeCartesDto(
                c.getId(),
                c.getPartenaire().getId(),
                c.getQuantite(),
                c.getDateCommande(),
                c.getStatut(),
                quantiteVendue,
                quantiteActivee);
    }
}
