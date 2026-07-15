package com.afriland.cartes.kyc.dto;

import com.afriland.cartes.kyc.DossierKyc;
import com.afriland.cartes.kyc.DossierKycHistorique;
import com.afriland.cartes.kyc.StatutDossier;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Vue publique minimale (EF-KYC-05, "suivi de dossier" sans authentification) :
 * ni PII client, ni identifiant partenaire, ni noms d'auteurs dans l'historique -
 * seul le statut du parcours est expose a qui connait la reference. Le PAN
 * n'apparait ici que deja masque ("1234 **** **** 5678", EF-CRT-03) - jamais
 * les blocs bruts.
 */
public record DossierKycPublicDto(
        String reference,
        StatutDossier statut,
        OffsetDateTime dateSoumission,
        String motifRejet,
        String panMasque,
        List<EtapePubliqueDto> historique
) {

    public static DossierKycPublicDto depuis(DossierKyc d, List<DossierKycHistorique> historique, String panMasque) {
        return new DossierKycPublicDto(
                d.getReference(),
                d.getStatut(),
                d.getDateSoumission(),
                d.getMotifRejet(),
                panMasque,
                historique.stream().map(h -> new EtapePubliqueDto(h.getStatut(), h.getHorodatage())).toList());
    }
}
