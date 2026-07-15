package com.afriland.cartes.rapatriement;

import com.afriland.cartes.kyc.Document;
import com.afriland.cartes.kyc.DocumentRepository;
import com.afriland.cartes.kyc.StatutRapatriement;
import com.afriland.cartes.kyc.storage.DocumentStoragePort;
import com.afriland.cartes.kyc.storage.Empreinte;
import com.afriland.cartes.notification.CanalNotification;
import com.afriland.cartes.notification.EvenementNotification;
import com.afriland.cartes.notification.NotificationService;
import com.afriland.cartes.rapatriement.dto.EtatRapatriementDto;
import com.afriland.cartes.rapatriement.dto.RapatriementResultatDto;
import com.afriland.cartes.utilisateur.RoleUtilisateur;
import com.afriland.cartes.utilisateur.UtilisateurInterne;
import com.afriland.cartes.utilisateur.UtilisateurInterneRepository;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * EF-DOC-03/05/07 : rapatriement planifie MinIO -> NAS, avec verification
 * d'integrite (empreinte), notification des administrateurs en cas d'echec
 * et nouvelle tentative automatique au prochain passage, puis purge MinIO
 * selon la politique de retention une fois le rapatriement confirme.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RapatriementService {

    private final DocumentRepository documentRepository;
    private final DocumentStoragePort documentStoragePort;
    private final NasStoragePort nasStoragePort;
    private final UtilisateurInterneRepository utilisateurInterneRepository;
    private final NotificationService notificationService;

    @Value("${app.rapatriement.retention-jours:0}")
    private int retentionJours;

    /**
     * EF-DOC-03 : frequence parametrable (proprietes app.rapatriement.cron).
     * {@code @Transactional} ici (pas seulement sur {@link #executer()}) : un
     * appel {@code this.executer()} depuis la meme classe ne passerait pas par
     * le proxy Spring et ignorerait silencieusement la demarcation transactionnelle
     * (auto-invocation) si elle n'etait posee qu'a l'interieur.
     */
    @Scheduled(cron = "${app.rapatriement.cron:0 */30 * * * *}")
    @Transactional
    public void executerTacheProgrammee() {
        RapatriementResultatDto resultat = executer();
        log.info("Rapatriement NAS (tache planifiee) : {} document(s) rapatrie(s), {} echec(s).", resultat.traites(), resultat.echecs());
    }

    @Transactional
    public RapatriementResultatDto executer() {
        List<Document> aTraiter = documentRepository.findByStatutRapatriementIn(
                List.of(StatutRapatriement.en_attente, StatutRapatriement.echec));

        int traites = 0;
        int echecs = 0;
        for (Document document : aTraiter) {
            if (traiterUnDocument(document)) {
                traites++;
            } else {
                echecs++;
            }
        }

        if (echecs > 0) {
            notifierAdministrateurs(echecs);
        }

        purgerMinioSiEligible();

        return new RapatriementResultatDto(traites, echecs);
    }

    @Transactional(readOnly = true)
    public EtatRapatriementDto etat() {
        long enAttente = 0;
        long rapatries = 0;
        long echecs = 0;
        for (Object[] ligne : documentRepository.compterParStatutRapatriement(null)) {
            StatutRapatriement statut = (StatutRapatriement) ligne[0];
            long compte = (Long) ligne[1];
            switch (statut) {
                case en_attente -> enAttente = compte;
                case rapatrie -> rapatries = compte;
                case echec -> echecs = compte;
            }
        }
        return new EtatRapatriementDto(enAttente, rapatries, echecs);
    }

    private boolean traiterUnDocument(Document document) {
        try {
            byte[] contenu = documentStoragePort.lire(document.getUriMinio());

            String empreinteRecalculee = Empreinte.calculer(contenu);
            if (!empreinteRecalculee.equals(document.getEmpreinte())) {
                document.setStatutRapatriement(StatutRapatriement.echec);
                log.error("Rapatriement : empreinte invalide pour le document {} (dossier {}) - fichier potentiellement corrompu.",
                        document.getId(), document.getDossier().getReference());
                return false;
            }

            String codePartenaire = document.getDossier().getPartenaire().getCodePartenaire();
            String cheminNas = nasStoragePort.archiver(
                    codePartenaire, document.getDossier().getReference(), document.getType(), contenu,
                    document.getDateDepot().toLocalDate());

            document.setCheminNas(cheminNas);
            document.setStatutRapatriement(StatutRapatriement.rapatrie);
            document.setDateRapatriement(OffsetDateTime.now());
            return true;
        } catch (Exception e) {
            document.setStatutRapatriement(StatutRapatriement.echec);
            log.error("Rapatriement en echec pour le document {} : {}", document.getId(), e.getMessage(), e);
            return false;
        }
    }

    private void notifierAdministrateurs(int nombreEchecs) {
        List<UtilisateurInterne> administrateurs = utilisateurInterneRepository.findByRole(RoleUtilisateur.admin);
        for (UtilisateurInterne administrateur : administrateurs) {
            notificationService.envoyer(administrateur.getActeur(), EvenementNotification.echec_rapatriement,
                    CanalNotification.in_app, Map.of("nombre", String.valueOf(nombreEchecs)));
        }
    }

    /** EF-DOC-05 : purge des objets MinIO deja rapatries, au-dela de la duree de retention parametrable. */
    private void purgerMinioSiEligible() {
        OffsetDateTime seuil = OffsetDateTime.now().minusDays(retentionJours);
        List<Document> eligibles = documentRepository.findByStatutRapatriementAndUriMinioIsNotNullAndDateRapatriementBefore(
                StatutRapatriement.rapatrie, seuil);
        for (Document document : eligibles) {
            try {
                documentStoragePort.purger(document.getUriMinio());
                document.setUriMinio(null);
            } catch (Exception e) {
                log.warn("Purge MinIO impossible pour le document {} : {}", document.getId(), e.getMessage());
            }
        }
    }
}
