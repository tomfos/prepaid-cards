package com.afriland.cartes.kyc.dto;

import com.afriland.cartes.kyc.CanalOrigine;
import com.afriland.cartes.kyc.Document;
import com.afriland.cartes.kyc.DossierKyc;
import com.afriland.cartes.kyc.DossierKycHistorique;
import com.afriland.cartes.kyc.StatutDossier;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/** Vue banque/partenaire complete d'un dossier KYC (miroir de {@code DossierKYC} du frontend). */
public record DossierKycDto(
        UUID id,
        String reference,
        ClientDto client,
        UUID partenaireId,
        String partenaireNom,
        CanalOrigine canalOrigine,
        StatutDossier statut,
        OffsetDateTime dateSoumission,
        String motifRejet,
        List<DocumentDto> documents,
        List<EtapeHistoriqueDto> historique
) {

    public static DossierKycDto depuis(DossierKyc d, List<Document> documents, List<DossierKycHistorique> historique) {
        return new DossierKycDto(
                d.getId(),
                d.getReference(),
                ClientDto.depuis(d.getClient()),
                d.getPartenaire().getId(),
                d.getPartenaire().getRaisonSociale(),
                d.getCanalOrigine(),
                d.getStatut(),
                d.getDateSoumission(),
                d.getMotifRejet(),
                documents.stream().map(DocumentDto::depuis).toList(),
                historique.stream().map(EtapeHistoriqueDto::depuis).toList());
    }
}
