package com.afriland.cartes.kyc;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DossierKycRepository extends JpaRepository<DossierKyc, UUID>, JpaSpecificationExecutor<DossierKyc> {

    Optional<DossierKyc> findByReferenceIgnoreCase(String reference);

    /** Genere atomiquement (cote base) le prochain numero de reference KYC-{annee}-000001... */
    @Query(value = "SELECT nextval('dossier_kyc_reference_seq')", nativeQuery = true)
    Long prochaineValeurSequenceReference();

    /**
     * Delai moyen (en jours) entre la soumission et la premiere entree
     * d'historique "paye" ou "active" ("vente" au sens du tableau de bord).
     */
    @Query(value = """
            SELECT AVG(EXTRACT(EPOCH FROM (h.horodatage - d.date_soumission)) / 86400.0)
            FROM dossier_kyc d
            JOIN LATERAL (
                SELECT horodatage FROM dossier_kyc_historique dh
                WHERE dh.dossier_id = d.id AND dh.statut IN ('paye', 'active')
                ORDER BY dh.horodatage ASC LIMIT 1
            ) h ON true
            WHERE (:partenaireId IS NULL OR d.partenaire_id = :partenaireId)
            """, nativeQuery = true)
    Double delaiMoyenTraitementJours(@Param("partenaireId") UUID partenaireId);

    /** Nombre de "ventes" (premiere entree paye/active) survenues dans l'intervalle [debut, fin[. */
    @Query(value = """
            SELECT COUNT(*) FROM (
                SELECT d.id, h.horodatage
                FROM dossier_kyc d
                JOIN LATERAL (
                    SELECT horodatage FROM dossier_kyc_historique dh
                    WHERE dh.dossier_id = d.id AND dh.statut IN ('paye', 'active')
                    ORDER BY dh.horodatage ASC LIMIT 1
                ) h ON true
                WHERE (:partenaireId IS NULL OR d.partenaire_id = :partenaireId)
            ) v
            WHERE v.horodatage >= :debut AND v.horodatage < :fin
            """, nativeQuery = true)
    long compterVentesEntre(@Param("partenaireId") UUID partenaireId, @Param("debut") OffsetDateTime debut, @Param("fin") OffsetDateTime fin);

    /** Repartition des ventes (premiere entree paye/active) par canal d'origine. */
    @Query(value = """
            SELECT d.canal_origine, COUNT(*)
            FROM dossier_kyc d
            WHERE d.statut IN ('paye', 'active')
              AND (:partenaireId IS NULL OR d.partenaire_id = :partenaireId)
            GROUP BY d.canal_origine
            """, nativeQuery = true)
    List<Object[]> ventesParCanal(@Param("partenaireId") UUID partenaireId);

    /** Classement (par nombre de dossiers "vendus") - utilise pour le Top partenaires du tableau de bord. */
    @Query(value = """
            SELECT partenaire_id, COUNT(*)
            FROM dossier_kyc
            WHERE statut IN ('paye', 'active')
            GROUP BY partenaire_id
            """, nativeQuery = true)
    List<Object[]> cartesVenduesParPartenaire();

    @Query(value = "SELECT partenaire_id, COUNT(*) FROM dossier_kyc GROUP BY partenaire_id", nativeQuery = true)
    List<Object[]> dossiersParPartenaire();
}
