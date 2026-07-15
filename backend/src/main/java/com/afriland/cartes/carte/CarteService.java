package com.afriland.cartes.carte;

import com.afriland.cartes.audit.AuditService;
import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.carte.dto.ActiverCarteRequest;
import com.afriland.cartes.carte.dto.CarteDto;
import com.afriland.cartes.common.exception.RessourceIntrouvableException;
import com.afriland.cartes.kyc.DossierKyc;
import com.afriland.cartes.kyc.DossierKycRepository;
import com.afriland.cartes.kyc.DossierKycService;
import com.afriland.cartes.kyc.StatutDossier;
import com.afriland.cartes.notification.CanalNotification;
import com.afriland.cartes.notification.EvenementNotification;
import com.afriland.cartes.notification.NotificationService;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CarteService {

    private final CarteRepository carteRepository;
    private final CommandeCartesRepository commandeCartesRepository;
    private final DossierKycRepository dossierKycRepository;
    private final DossierKycService dossierKycService;
    private final NotificationService notificationService;
    private final AuditService auditService;

    /**
     * EF-CRT-01/02/03 : activation par un agent habilite. Genere le PAN (blocs
     * 1 et 4 UNIQUEMENT, generes independamment - voir {@link PanGenerator}) et
     * fait passer le dossier KYC concerne au statut "active".
     */
    @Transactional
    public CarteDto activer(AuthenticatedUser appelant, ActiverCarteRequest requete) {
        CommandeCartes commande = commandeCartesRepository.findById(requete.commandeId())
                .orElseThrow(() -> new RessourceIntrouvableException("Commande introuvable : " + requete.commandeId()));
        if (commande.getStatut() != StatutCommande.livree) {
            throw new IllegalStateException("Cette commande n'a pas encore ete livree : impossible d'en activer une carte.");
        }

        long dejaEmises = carteRepository.countByCommande_Id(commande.getId());
        if (dejaEmises >= commande.getQuantite()) {
            throw new IllegalStateException("Le stock de cartes de cette commande est epuise.");
        }

        DossierKyc dossier = dossierKycRepository.findById(requete.dossierId())
                .orElseThrow(() -> new RessourceIntrouvableException("Dossier KYC introuvable : " + requete.dossierId()));
        if (dossier.getStatut() == StatutDossier.rejete) {
            throw new IllegalStateException("Ce dossier KYC a ete rejete : aucune carte ne peut y etre rattachee.");
        }
        if (dossier.getStatut() == StatutDossier.active) {
            throw new IllegalStateException("Ce dossier KYC a deja une carte activee.");
        }
        if (!dossier.getPartenaire().getId().equals(commande.getPartenaire().getId())) {
            throw new IllegalStateException("Le dossier KYC et la commande de cartes doivent appartenir au meme partenaire.");
        }
        if (carteRepository.existsByDossier_Id(dossier.getId())) {
            throw new IllegalStateException("Ce dossier KYC possede deja une carte activee.");
        }

        Carte carte = new Carte();
        carte.setPanBloc1(PanGenerator.genererBloc());
        carte.setPanBloc4(PanGenerator.genererBloc());
        carte.setStatut(StatutCarte.activee);
        carte.setDateActivation(LocalDate.now());
        carte.setReferenceAgentExterne(requete.referenceAgentExterne());
        carte.setCommande(commande);
        carte.setDossier(dossier);
        carteRepository.save(carte);

        dossierKycService.marquerActive(dossier.getId(), appelant.nomAffiche());

        notificationService.envoyer(
                dossier.getClient().getActeur(), EvenementNotification.carte_activee, CanalNotification.email, Map.of());

        auditService.enregistrer(appelant, "Activation de carte", "CARTE", commande.getPartenaire().getId(),
                Map.of("dossierReference", dossier.getReference(), "carteId", carte.getId().toString()));

        return CarteDto.depuis(carte);
    }

    @Transactional
    public CarteDto bloquer(AuthenticatedUser appelant, UUID id) {
        Carte carte = trouverOuLever(id);
        if (carte.getStatut() != StatutCarte.activee) {
            throw new IllegalStateException("Seule une carte activee peut etre bloquee.");
        }
        carte.setStatut(StatutCarte.bloquee);
        auditService.enregistrer(appelant, "Blocage de carte", "CARTE", carte.getCommande().getPartenaire().getId(),
                Map.of("carteId", carte.getId().toString()));
        return CarteDto.depuis(carte);
    }

    @Transactional(readOnly = true)
    public Page<CarteDto> lister(
            AuthenticatedUser appelant, UUID partenaireIdDemande, UUID commandeId, StatutCarte statut, Pageable pageable) {

        UUID partenaireIdEffectif = appelant.estUnPartenaire() ? appelant.partenaireId() : partenaireIdDemande;

        Specification<Carte> specification = Specification
                .where(CarteSpecifications.partenaireEgal(partenaireIdEffectif))
                .and(CarteSpecifications.commandeEgale(commandeId))
                .and(CarteSpecifications.statutEgal(statut));

        return carteRepository.findAll(specification, pageable).map(CarteDto::depuis);
    }

    @Transactional(readOnly = true)
    public CarteDto obtenir(AuthenticatedUser appelant, UUID id) {
        Carte carte = trouverOuLever(id);
        verifierCloisonnement(appelant, carte);
        return CarteDto.depuis(carte);
    }

    @Transactional(readOnly = true)
    public CarteDto obtenirParDossier(AuthenticatedUser appelant, UUID dossierId) {
        Carte carte = carteRepository.findByDossier_Id(dossierId)
                .orElseThrow(() -> new RessourceIntrouvableException("Aucune carte activee pour ce dossier : " + dossierId));
        verifierCloisonnement(appelant, carte);
        return CarteDto.depuis(carte);
    }

    private void verifierCloisonnement(AuthenticatedUser appelant, Carte carte) {
        if (appelant.estUnPartenaire() && !carte.getCommande().getPartenaire().getId().equals(appelant.partenaireId())) {
            throw new RessourceIntrouvableException("Carte introuvable : " + carte.getId());
        }
    }

    private Carte trouverOuLever(UUID id) {
        return carteRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Carte introuvable : " + id));
    }
}
