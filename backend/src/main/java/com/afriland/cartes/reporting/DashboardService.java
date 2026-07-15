package com.afriland.cartes.reporting;

import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.carte.CarteRepository;
import com.afriland.cartes.carte.StatutCarte;
import com.afriland.cartes.kyc.DocumentRepository;
import com.afriland.cartes.kyc.DossierKycRepository;
import com.afriland.cartes.kyc.DossierKycSpecifications;
import com.afriland.cartes.kyc.StatutDossier;
import com.afriland.cartes.notification.CanalNotification;
import com.afriland.cartes.notification.NotificationRepository;
import com.afriland.cartes.notification.StatutEnvoiNotification;
import com.afriland.cartes.partenaire.Partenaire;
import com.afriland.cartes.partenaire.PartenaireRepository;
import com.afriland.cartes.reporting.dto.TableauDeBordDto;
import com.afriland.cartes.reporting.dto.TableauDeBordDto.ClassementPartenaireDto;
import com.afriland.cartes.reporting.dto.TableauDeBordDto.DossierStatutCompteDto;
import com.afriland.cartes.reporting.dto.TableauDeBordDto.EtatRapatriementDto;
import com.afriland.cartes.reporting.dto.TableauDeBordDto.MetriqueServiceDto;
import com.afriland.cartes.reporting.dto.TableauDeBordDto.NotificationsEnvoyeesDto;
import com.afriland.cartes.reporting.dto.TableauDeBordDto.RepartitionTransactionDto;
import com.afriland.cartes.reporting.dto.TableauDeBordDto.VenteJourDto;
import com.afriland.cartes.reporting.dto.TableauDeBordDto.VentesParCanalDto;
import com.afriland.cartes.transaction.TransactionRepository;
import com.afriland.cartes.transaction.dto.TransactionDto;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final long OBJECTIF_CARTES = 1_000_000;
    private static final List<StatutDossier> STATUTS_VENDU = List.of(StatutDossier.paye, StatutDossier.active);

    private final DossierKycRepository dossierKycRepository;
    private final CarteRepository carteRepository;
    private final TransactionRepository transactionRepository;
    private final DocumentRepository documentRepository;
    private final NotificationRepository notificationRepository;
    private final PartenaireRepository partenaireRepository;
    private final MetriqueApplicativeService metriqueApplicativeService;

    @Transactional(readOnly = true)
    public TableauDeBordDto obtenir(AuthenticatedUser appelant) {
        boolean vueBanque = !appelant.estUnPartenaire();
        UUID partenaireId = vueBanque ? null : appelant.partenaireId();

        long cartesVendues = dossierKycRepository.count(
                DossierKycSpecifications.statutParmi(STATUTS_VENDU).and(DossierKycSpecifications.partenaireEgal(partenaireId)));
        double progressionObjectifPct = Math.min(100.0, cartesVendues * 100.0 / OBJECTIF_CARTES);
        long cartesActivees = carteRepository.compterParStatut(StatutCarte.activee, partenaireId);

        List<DossierStatutCompteDto> dossiersParStatut = Arrays.stream(StatutDossier.values())
                .map(statut -> new DossierStatutCompteDto(statut, dossierKycRepository.count(
                        DossierKycSpecifications.statutEgal(statut).and(DossierKycSpecifications.partenaireEgal(partenaireId)))))
                .toList();

        double delaiMoyenTraitementJours = arrondir(
                Optional.ofNullable(dossierKycRepository.delaiMoyenTraitementJours(partenaireId)).orElse(0.0));

        OffsetDateTime maintenant = OffsetDateTime.now();
        OffsetDateTime debut30j = maintenant.minusDays(30);
        OffsetDateTime debut60j = maintenant.minusDays(60);

        BigDecimal montant30j = transactionRepository.sommeMontantEntre(partenaireId, debut30j, maintenant);
        RepartitionTransactionDto repartition30j = mapperRepartition(transactionRepository.repartitionStatutEntre(partenaireId, debut30j, maintenant));
        long total30j = repartition30j.succes() + repartition30j.enAttente() + repartition30j.echec();
        double tauxSucces30j = total30j == 0 ? 0 : arrondir(repartition30j.succes() * 100.0 / total30j);

        BigDecimal montantPrecedent = transactionRepository.sommeMontantEntre(partenaireId, debut60j, debut30j);
        RepartitionTransactionDto repartitionPrecedente = mapperRepartition(transactionRepository.repartitionStatutEntre(partenaireId, debut60j, debut30j));
        long totalPrecedent = repartitionPrecedente.succes() + repartitionPrecedente.enAttente() + repartitionPrecedente.echec();
        double tauxSuccesPrecedent = totalPrecedent == 0 ? 0 : arrondir(repartitionPrecedente.succes() * 100.0 / totalPrecedent);

        double montant30jD = montant30j.doubleValue();
        double montantPrecedentD = montantPrecedent.doubleValue();
        double evolutionMontantPct = montantPrecedentD == 0
                ? (montant30jD > 0 ? 100.0 : 0.0)
                : arrondir((montant30jD - montantPrecedentD) / montantPrecedentD * 100.0);
        double evolutionTauxSuccesPts = arrondir(tauxSucces30j - tauxSuccesPrecedent);

        List<VenteJourDto> ventesParJour14j = transactionRepository.montantParJourDepuis(partenaireId, maintenant.minusDays(14)).stream()
                .map(ligne -> new VenteJourDto(((Instant) ligne[0]).atOffset(ZoneOffset.UTC).toLocalDate(), (BigDecimal) ligne[1]))
                .toList();

        List<ClassementPartenaireDto> topPartenaires = vueBanque ? construireClassement() : List.of();

        List<TransactionDto> activiteRecente = (vueBanque
                ? transactionRepository.findTop8ByOrderByHorodatageDesc()
                : transactionRepository.findTop8ByPartenaire_IdOrderByHorodatageDesc(partenaireId))
                .stream().map(TransactionDto::depuis).toList();

        List<MetriqueServiceDto> metriquesServices = vueBanque ? metriqueApplicativeService.metriquesParEndpoint() : List.of();
        MetriqueServiceDto serviceLePlusSollicite = metriquesServices.isEmpty() ? null : metriquesServices.get(0);

        EtatRapatriementDto etatRapatriement = mapperRapatriement(documentRepository.compterParStatutRapatriement(partenaireId));
        List<VentesParCanalDto> ventesParCanal = mapperVentesParCanal(dossierKycRepository.ventesParCanal(partenaireId));
        NotificationsEnvoyeesDto notificationsEnvoyees = construireNotifications(vueBanque, partenaireId);

        ZoneOffset decalage = maintenant.getOffset();
        OffsetDateTime debutAujourdhui = maintenant.toLocalDate().atStartOfDay(decalage).toOffsetDateTime();
        OffsetDateTime debutHier = debutAujourdhui.minusDays(1);
        long ventesAujourdhui = dossierKycRepository.compterVentesEntre(partenaireId, debutAujourdhui, maintenant);
        long ventesHier = dossierKycRepository.compterVentesEntre(partenaireId, debutHier, debutAujourdhui);

        return new TableauDeBordDto(
                cartesVendues, progressionObjectifPct, cartesActivees, dossiersParStatut, delaiMoyenTraitementJours,
                montant30j, tauxSucces30j, repartition30j, ventesParJour14j, topPartenaires, activiteRecente,
                metriquesServices, serviceLePlusSollicite, etatRapatriement, ventesParCanal, notificationsEnvoyees,
                montantPrecedent, evolutionMontantPct, tauxSuccesPrecedent, evolutionTauxSuccesPts, ventesAujourdhui, ventesHier);
    }

    private List<ClassementPartenaireDto> construireClassement() {
        Map<UUID, Long> dossiersParPartenaire = versMap(dossierKycRepository.dossiersParPartenaire());
        Map<UUID, Long> cartesVenduesParPartenaire = versMap(dossierKycRepository.cartesVenduesParPartenaire());

        return transactionRepository.agregatParPartenaire().stream()
                .map(ligne -> {
                    UUID partenaireId = (UUID) ligne[0];
                    long volume = ((Number) ligne[1]).longValue();
                    BigDecimal montant = (BigDecimal) ligne[2];
                    Optional<Partenaire> partenaire = partenaireRepository.findById(partenaireId);
                    return partenaire.map(p -> new ClassementPartenaireDto(
                            partenaireId, p.getRaisonSociale(), volume, montant,
                            dossiersParPartenaire.getOrDefault(partenaireId, 0L),
                            cartesVenduesParPartenaire.getOrDefault(partenaireId, 0L)));
                })
                .filter(Optional::isPresent)
                .map(Optional::get)
                .sorted((a, b) -> b.montantEncaisse().compareTo(a.montantEncaisse()))
                .limit(5)
                .toList();
    }

    private NotificationsEnvoyeesDto construireNotifications(boolean vueBanque, UUID partenaireId) {
        long total = vueBanque ? notificationRepository.count() : notificationRepository.countByDestinataire_Id(partenaireId);
        long echecs = vueBanque
                ? notificationRepository.countByStatutEnvoi(StatutEnvoiNotification.echouee)
                : notificationRepository.countByStatutEnvoiAndDestinataire_Id(StatutEnvoiNotification.echouee, partenaireId);

        long email = 0;
        long sms = 0;
        long inApp = 0;
        for (Object[] ligne : notificationRepository.compterParCanal(vueBanque ? null : partenaireId)) {
            CanalNotification canal = (CanalNotification) ligne[0];
            long compte = (Long) ligne[1];
            switch (canal) {
                case email -> email = compte;
                case sms -> sms = compte;
                case in_app -> inApp = compte;
            }
        }
        double tauxEchecPct = total == 0 ? 0 : arrondir(echecs * 100.0 / total);
        return new NotificationsEnvoyeesDto(total, email, sms, inApp, tauxEchecPct);
    }

    private RepartitionTransactionDto mapperRepartition(List<Object[]> lignes) {
        long succes = 0;
        long enAttente = 0;
        long echec = 0;
        for (Object[] ligne : lignes) {
            String statut = (String) ligne[0];
            long compte = ((Number) ligne[1]).longValue();
            switch (statut) {
                case "succes" -> succes = compte;
                case "en_attente" -> enAttente = compte;
                case "echec" -> echec = compte;
                default -> { }
            }
        }
        return new RepartitionTransactionDto(succes, enAttente, echec);
    }

    private EtatRapatriementDto mapperRapatriement(List<Object[]> lignes) {
        long enAttente = 0;
        long rapatries = 0;
        long echecs = 0;
        for (Object[] ligne : lignes) {
            String statut = ligne[0].toString();
            long compte = ((Number) ligne[1]).longValue();
            switch (statut) {
                case "en_attente" -> enAttente = compte;
                case "rapatrie" -> rapatries = compte;
                case "echec" -> echecs = compte;
                default -> { }
            }
        }
        return new EtatRapatriementDto(enAttente, rapatries, echecs);
    }

    private List<VentesParCanalDto> mapperVentesParCanal(List<Object[]> lignes) {
        long total = lignes.stream().mapToLong(l -> ((Number) l[1]).longValue()).sum();
        long totalEffectif = total == 0 ? 1 : total;
        return lignes.stream()
                .map(ligne -> {
                    String canal = ligne[0] != null ? ligne[0].toString() : "inconnu";
                    long compte = ((Number) ligne[1]).longValue();
                    return new VentesParCanalDto(canal, compte, arrondir(compte * 100.0 / totalEffectif));
                })
                .sorted((a, b) -> Long.compare(b.total(), a.total()))
                .toList();
    }

    private Map<UUID, Long> versMap(List<Object[]> lignes) {
        Map<UUID, Long> resultat = new HashMap<>();
        for (Object[] ligne : lignes) {
            resultat.put((UUID) ligne[0], ((Number) ligne[1]).longValue());
        }
        return resultat;
    }

    private double arrondir(double valeur) {
        return Math.round(valeur * 10) / 10.0;
    }
}
