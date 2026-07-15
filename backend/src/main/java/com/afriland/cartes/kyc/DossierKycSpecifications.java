package com.afriland.cartes.kyc;

import jakarta.persistence.criteria.Join;
import java.util.Collection;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

/** Filtres combinables pour la liste paginee des dossiers KYC (GET /dossiers-kyc). */
public final class DossierKycSpecifications {

    private DossierKycSpecifications() {
    }

    public static Specification<DossierKyc> partenaireEgal(UUID partenaireId) {
        return (root, query, cb) -> partenaireId == null ? null : cb.equal(root.get("partenaire").get("id"), partenaireId);
    }

    public static Specification<DossierKyc> statutEgal(StatutDossier statut) {
        return (root, query, cb) -> statut == null ? null : cb.equal(root.get("statut"), statut);
    }

    /** Un dossier est considere "vendu" une fois paye ou la carte activee (paye est en pratique inatteignable, module Paiement abandonne). */
    public static Specification<DossierKyc> statutParmi(Collection<StatutDossier> statuts) {
        return (root, query, cb) -> (statuts == null || statuts.isEmpty()) ? null : root.get("statut").in(statuts);
    }

    /** EF-KYC-07 : recherche rapide par reference, numero de CNI ou nom/prenom du client. */
    public static Specification<DossierKyc> rechercheTexte(String recherche) {
        return (root, query, cb) -> {
            if (recherche == null || recherche.isBlank()) {
                return null;
            }
            String motif = "%" + recherche.trim().toLowerCase() + "%";
            Join<Object, Object> client = root.join("client");
            Join<Object, Object> acteur = client.join("acteur");
            return cb.or(
                    cb.like(cb.lower(root.get("reference")), motif),
                    cb.like(cb.lower(client.get("numeroCni")), motif),
                    cb.like(cb.lower(client.get("prenom")), motif),
                    cb.like(cb.lower(acteur.get("nom")), motif));
        };
    }
}
