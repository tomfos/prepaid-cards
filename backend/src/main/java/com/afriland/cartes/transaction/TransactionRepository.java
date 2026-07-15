package com.afriland.cartes.transaction;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<TransactionFlux, UUID>, JpaSpecificationExecutor<TransactionFlux> {

    @Query(value = """
            SELECT COALESCE(SUM(montant), 0) FROM transaction_flux
            WHERE statut = 'succes' AND horodatage >= :debut AND horodatage < :fin
              AND (:partenaireId IS NULL OR partenaire_id = :partenaireId)
            """, nativeQuery = true)
    BigDecimal sommeMontantEntre(@Param("partenaireId") UUID partenaireId, @Param("debut") OffsetDateTime debut, @Param("fin") OffsetDateTime fin);

    @Query(value = """
            SELECT statut, COUNT(*) FROM transaction_flux
            WHERE horodatage >= :debut AND horodatage < :fin
              AND (:partenaireId IS NULL OR partenaire_id = :partenaireId)
            GROUP BY statut
            """, nativeQuery = true)
    List<Object[]> repartitionStatutEntre(@Param("partenaireId") UUID partenaireId, @Param("debut") OffsetDateTime debut, @Param("fin") OffsetDateTime fin);

    /** Serie quotidienne (montant encaisse, transactions reussies) depuis {@code debut} - pour le graphe des ventes. */
    @Query(value = """
            SELECT date_trunc('day', horodatage) AS jour, COALESCE(SUM(montant), 0)
            FROM transaction_flux
            WHERE statut = 'succes' AND horodatage >= :debut
              AND (:partenaireId IS NULL OR partenaire_id = :partenaireId)
            GROUP BY jour ORDER BY jour
            """, nativeQuery = true)
    List<Object[]> montantParJourDepuis(@Param("partenaireId") UUID partenaireId, @Param("debut") OffsetDateTime debut);

    /** Agregat brut (volume, montant encaisse) par partenaire - assemble cote service pour le classement. */
    @Query(value = """
            SELECT partenaire_id, COUNT(*), COALESCE(SUM(CASE WHEN statut = 'succes' THEN montant ELSE 0 END), 0)
            FROM transaction_flux
            GROUP BY partenaire_id
            """, nativeQuery = true)
    List<Object[]> agregatParPartenaire();

    List<TransactionFlux> findTop8ByOrderByHorodatageDesc();

    List<TransactionFlux> findTop8ByPartenaire_IdOrderByHorodatageDesc(UUID partenaireId);
}
