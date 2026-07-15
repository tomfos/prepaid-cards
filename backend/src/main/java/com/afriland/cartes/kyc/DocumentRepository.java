package com.afriland.cartes.kyc;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DocumentRepository extends JpaRepository<Document, UUID> {

    List<Document> findByDossier_Id(UUID dossierId);

    List<Document> findByDossier_IdIn(List<UUID> dossierIds);

    @Query("SELECT d.statutRapatriement, COUNT(d) FROM Document d "
            + "WHERE (:partenaireId IS NULL OR d.dossier.partenaire.id = :partenaireId) GROUP BY d.statutRapatriement")
    List<Object[]> compterParStatutRapatriement(@Param("partenaireId") UUID partenaireId);

    /** EF-DOC-07 : "en_attente" (jamais traites) et "echec" (retente automatiquement au prochain passage). */
    List<Document> findByStatutRapatriementIn(List<StatutRapatriement> statuts);

    /** EF-DOC-05 : candidats a la purge MinIO - deja rapatries, pas encore purges, au-dela de la retention. */
    List<Document> findByStatutRapatriementAndUriMinioIsNotNullAndDateRapatriementBefore(
            StatutRapatriement statut, OffsetDateTime seuil);
}
