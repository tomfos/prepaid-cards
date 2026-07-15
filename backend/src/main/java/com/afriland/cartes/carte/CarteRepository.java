package com.afriland.cartes.carte;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CarteRepository extends JpaRepository<Carte, UUID>, JpaSpecificationExecutor<Carte> {

    List<Carte> findByCommande_IdIn(List<UUID> commandeIds);

    long countByCommande_Id(UUID commandeId);

    Optional<Carte> findByDossier_Id(UUID dossierId);

    boolean existsByDossier_Id(UUID dossierId);

    @Query("SELECT COUNT(c) FROM Carte c WHERE c.statut = :statut AND (:partenaireId IS NULL OR c.commande.partenaire.id = :partenaireId)")
    long compterParStatut(@Param("statut") StatutCarte statut, @Param("partenaireId") UUID partenaireId);
}
