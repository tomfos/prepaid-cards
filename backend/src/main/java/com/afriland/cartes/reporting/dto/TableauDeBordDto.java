package com.afriland.cartes.reporting.dto;

import com.afriland.cartes.kyc.StatutDossier;
import com.afriland.cartes.transaction.dto.TransactionDto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Agregations du tableau de bord decisionnel (EF-REP-01/03/05). Une seule
 * forme de reponse pour la banque (vision globale) et pour un partenaire
 * (vision cloisonnee sur ses propres donnees) - certaines listes restent
 * vides cote partenaire quand elles n'ont pas de sens hors contexte banque
 * (classement, metriques techniques).
 */
public record TableauDeBordDto(
        long cartesVendues,
        double progressionObjectifPct,
        long cartesActivees,
        List<DossierStatutCompteDto> dossiersParStatut,
        double delaiMoyenTraitementJours,
        BigDecimal montantEncaisse30j,
        double tauxSucces30j,
        RepartitionTransactionDto repartitionStatutTransaction30j,
        List<VenteJourDto> ventesParJour14j,
        List<ClassementPartenaireDto> topPartenaires,
        List<TransactionDto> activiteRecente,
        List<MetriqueServiceDto> metriquesServices,
        MetriqueServiceDto serviceLePlusSollicite,
        EtatRapatriementDto etatRapatriement,
        List<VentesParCanalDto> ventesParCanal,
        NotificationsEnvoyeesDto notificationsEnvoyees,
        BigDecimal montantEncaissePeriodePrecedente,
        double evolutionMontantPct,
        double tauxSuccesPeriodePrecedente,
        double evolutionTauxSuccesPts,
        long ventesAujourdhui,
        long ventesHier
) {

    public record DossierStatutCompteDto(StatutDossier statut, long total) {
    }

    public record VenteJourDto(LocalDate jour, BigDecimal total) {
    }

    public record RepartitionTransactionDto(long succes, long enAttente, long echec) {
    }

    public record ClassementPartenaireDto(
            UUID partenaireId, String raisonSociale, long volumeTransactions,
            BigDecimal montantEncaisse, long dossiers, long cartesVendues) {
    }

    /** {@code service} = gabarit d'URI (issu des metriques Actuator/Micrometer reelles, pas de donnee simulee). */
    public record MetriqueServiceDto(String service, long appelsTotal, double tempsReponseMoyenMs, double tauxErreurPct) {
    }

    public record EtatRapatriementDto(long enAttente, long rapatries, long echecs) {
    }

    public record VentesParCanalDto(String canal, long total, double pct) {
    }

    public record NotificationsEnvoyeesDto(long total, long email, long sms, long inApp, double tauxEchecPct) {
    }
}
