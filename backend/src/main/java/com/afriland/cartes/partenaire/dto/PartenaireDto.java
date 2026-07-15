package com.afriland.cartes.partenaire.dto;

import com.afriland.cartes.partenaire.CategoriePartenaire;
import com.afriland.cartes.partenaire.ModeIntegration;
import com.afriland.cartes.partenaire.Partenaire;
import com.afriland.cartes.partenaire.StatutPartenaire;
import com.afriland.cartes.partenaire.TypePartenaire;
import java.time.LocalDate;
import java.util.UUID;

/** Miroir exact de l'interface {@code Partenaire} du frontend (partenaire.model.ts). */
public record PartenaireDto(
        UUID id,
        String nom,
        String raisonSociale,
        TypePartenaire type,
        CategoriePartenaire categorie,
        ContactDto contact,
        StatutPartenaire statut,
        LocalDate dateOnboarding,
        ModeIntegration modeIntegration,
        String lienPlateforme,
        String logoUrl,
        String couleurMarque,
        String codePartenaire
) {

    public static PartenaireDto depuis(Partenaire p) {
        return new PartenaireDto(
                p.getId(),
                p.getActeur().getNom(),
                p.getRaisonSociale(),
                p.getTypePartenaire(),
                p.getCategorie(),
                new ContactDto(p.getContactNom(), p.getContactEmail(), p.getContactTelephone()),
                p.getStatut(),
                p.getDateOnboarding(),
                p.getModeIntegration(),
                p.getLienPlateforme(),
                p.getLogoUrl(),
                p.getCouleurMarque(),
                p.getCodePartenaire());
    }
}
