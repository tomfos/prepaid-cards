package com.afriland.cartes.carte.dto;

import com.afriland.cartes.carte.Carte;
import com.afriland.cartes.carte.StatutCarte;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Miroir de l'interface {@code Carte} du frontend (carte.model.ts). Ne porte
 * QUE panBloc1/panBloc4 (EF-CRT-03) - il n'existe structurellement aucun
 * champ pour les blocs 2 et 3 dans ce projet, cote backend comme frontend.
 */
public record CarteDto(
        UUID id,
        String panBloc1,
        String panBloc4,
        StatutCarte statut,
        UUID dossierId,
        UUID commandeId,
        String referenceAgentExterne,
        LocalDate dateActivation
) {

    public static CarteDto depuis(Carte c) {
        return new CarteDto(
                c.getId(),
                c.getPanBloc1(),
                c.getPanBloc4(),
                c.getStatut(),
                c.getDossier() != null ? c.getDossier().getId() : null,
                c.getCommande().getId(),
                c.getReferenceAgentExterne(),
                c.getDateActivation());
    }
}
