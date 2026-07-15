package com.afriland.cartes.kyc.dto;

import com.afriland.cartes.kyc.Document;
import com.afriland.cartes.kyc.StatutRapatriement;
import com.afriland.cartes.kyc.TypeDocument;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Miroir de l'interface {@code DocumentKYC} du frontend (kyc.model.ts). */
public record DocumentDto(
        UUID id,
        UUID dossierId,
        TypeDocument type,
        String uriMinIO,
        String referenceNAS,
        String empreinte,
        StatutRapatriement statutRapatriement,
        OffsetDateTime dateDepot,
        OffsetDateTime dateRapatriement,
        Integer tailleKo,
        String bucket
) {

    public static DocumentDto depuis(Document d) {
        return new DocumentDto(
                d.getId(),
                d.getDossier().getId(),
                d.getType(),
                d.getUriMinio(),
                d.getCheminNas(),
                d.getEmpreinte(),
                d.getStatutRapatriement(),
                d.getDateDepot(),
                d.getDateRapatriement(),
                d.getTailleKo(),
                d.getBucket());
    }
}
