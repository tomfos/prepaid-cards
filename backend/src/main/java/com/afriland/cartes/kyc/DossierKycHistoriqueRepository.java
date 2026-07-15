package com.afriland.cartes.kyc;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DossierKycHistoriqueRepository extends JpaRepository<DossierKycHistorique, UUID> {

    List<DossierKycHistorique> findByDossier_IdOrderByHorodatageAsc(UUID dossierId);

    List<DossierKycHistorique> findByDossier_IdInOrderByHorodatageAsc(List<UUID> dossierIds);
}
