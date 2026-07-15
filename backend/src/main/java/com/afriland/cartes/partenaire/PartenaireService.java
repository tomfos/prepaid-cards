package com.afriland.cartes.partenaire;

import com.afriland.cartes.acteur.Acteur;
import com.afriland.cartes.acteur.ActeurRepository;
import com.afriland.cartes.acteur.TypeActeur;
import com.afriland.cartes.audit.AuditService;
import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.common.exception.RessourceIntrouvableException;
import com.afriland.cartes.credential.CredentialApiService;
import com.afriland.cartes.credential.dto.CredentialApiCreeDto;
import com.afriland.cartes.notification.CanalNotification;
import com.afriland.cartes.notification.EvenementNotification;
import com.afriland.cartes.notification.NotificationService;
import com.afriland.cartes.partenaire.dto.CreatePartenaireRequest;
import com.afriland.cartes.partenaire.dto.PartenaireCreeDto;
import com.afriland.cartes.partenaire.dto.PartenaireDto;
import com.afriland.cartes.partenaire.dto.UpdatePartenaireRequest;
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
public class PartenaireService {

    private static final String ENTITE = "PARTENAIRE";

    private final PartenaireRepository partenaireRepository;
    private final PartenaireExterneRepository partenaireExterneRepository;
    private final PartenaireInterneRepository partenaireInterneRepository;
    private final ActeurRepository acteurRepository;
    private final CredentialApiService credentialApiService;
    private final NotificationService notificationService;
    private final AuditService auditService;

    @Transactional
    public PartenaireCreeDto creer(AuthenticatedUser appelant, CreatePartenaireRequest requete) {
        Acteur acteur = new Acteur();
        acteur.setNom(requete.raisonSociale());
        acteur.setTypeActeur(TypeActeur.partenaire);
        acteurRepository.save(acteur);

        Partenaire partenaire = new Partenaire();
        partenaire.setActeur(acteur);
        partenaire.setRaisonSociale(requete.raisonSociale());
        partenaire.setTypePartenaire(requete.type());
        partenaire.setStatut(StatutPartenaire.actif);
        partenaire.setDateOnboarding(LocalDate.now());
        partenaire.setContactNom(requete.contactNom());
        partenaire.setContactEmail(requete.contactEmail());
        partenaire.setContactTelephone(requete.contactTelephone());
        partenaire.setModeIntegration(requete.modeIntegration());
        partenaire.setLogoUrl(requete.logoUrl());
        partenaire.setCouleurMarque(requete.couleurMarque());
        partenaire.setCodePartenaire(genererCodePartenaire());
        partenaire.setLienPlateforme(resoudreLienPlateforme(requete, partenaire.getCodePartenaire()));

        partenaireRepository.save(partenaire);
        CredentialApiCreeDto credentialInitial = creerLigneSousType(partenaire);

        // NOTE : l'envoi par email du lien plateforme + identifiants (EF-PRT-02)
        // sera branche par le module Notifications (aucun EvenementNotification dedie n'existe).

        auditService.enregistrer(appelant, "Création de partenaire", ENTITE, partenaire.getId(),
                Map.of("raisonSociale", partenaire.getRaisonSociale(), "type", partenaire.getTypePartenaire().name(),
                        "codePartenaire", partenaire.getCodePartenaire()));

        return new PartenaireCreeDto(PartenaireDto.depuis(partenaire), credentialInitial);
    }

    @Transactional(readOnly = true)
    public Page<PartenaireDto> lister(StatutPartenaire statut, TypePartenaire type, String recherche, Pageable pageable) {
        Specification<Partenaire> specification = Specification
                .where(PartenaireSpecifications.statutEgal(statut))
                .and(PartenaireSpecifications.typeEgal(type))
                .and(PartenaireSpecifications.rechercheTexte(recherche));
        return partenaireRepository.findAll(specification, pageable).map(PartenaireDto::depuis);
    }

    @Transactional(readOnly = true)
    public PartenaireDto obtenir(UUID id) {
        return PartenaireDto.depuis(trouverOuLever(id));
    }

    @Transactional
    public PartenaireDto modifier(AuthenticatedUser appelant, UUID id, UpdatePartenaireRequest requete) {
        Partenaire partenaire = trouverOuLever(id);

        if (requete.raisonSociale() != null && !requete.raisonSociale().isBlank()) {
            partenaire.setRaisonSociale(requete.raisonSociale());
            partenaire.getActeur().setNom(requete.raisonSociale());
        }
        if (requete.contactNom() != null) {
            partenaire.setContactNom(requete.contactNom());
        }
        if (requete.contactEmail() != null) {
            partenaire.setContactEmail(requete.contactEmail());
        }
        if (requete.contactTelephone() != null) {
            partenaire.setContactTelephone(requete.contactTelephone());
        }
        if (requete.modeIntegration() != null) {
            partenaire.setModeIntegration(requete.modeIntegration());
        }
        if (requete.lienPlateforme() != null) {
            partenaire.setLienPlateforme(requete.lienPlateforme());
        }
        if (requete.logoUrl() != null) {
            partenaire.setLogoUrl(requete.logoUrl());
        }
        if (requete.couleurMarque() != null) {
            partenaire.setCouleurMarque(requete.couleurMarque());
        }

        auditService.enregistrer(appelant, "Modification de partenaire", ENTITE, partenaire.getId(), Map.of());

        return PartenaireDto.depuis(partenaire);
    }

    @Transactional
    public PartenaireDto suspendre(AuthenticatedUser appelant, UUID id) {
        Partenaire partenaire = trouverOuLever(id);
        if (partenaire.getStatut() == StatutPartenaire.supprime) {
            throw new IllegalStateException("Un partenaire supprime ne peut pas etre suspendu.");
        }
        partenaire.setStatut(StatutPartenaire.suspendu);
        // NOTE : les credentials restent actifs en base (une suspension est reversible,
        // contrairement a la suppression) - c'est au futur module Gateway de rejeter tout
        // appel provenant d'un partenaire dont le statut n'est pas "actif", quel que soit
        // l'etat individuel de ses credentials.
        notificationService.envoyer(
                partenaire.getActeur(), EvenementNotification.partenaire_suspendu, CanalNotification.email, Map.of());
        auditService.enregistrer(appelant, "Suspension de partenaire", ENTITE, partenaire.getId(), Map.of());
        return PartenaireDto.depuis(partenaire);
    }

    @Transactional
    public PartenaireDto reactiver(AuthenticatedUser appelant, UUID id) {
        Partenaire partenaire = trouverOuLever(id);
        if (partenaire.getStatut() != StatutPartenaire.suspendu) {
            throw new IllegalStateException("Seul un partenaire suspendu peut etre reactive.");
        }
        partenaire.setStatut(StatutPartenaire.actif);
        auditService.enregistrer(appelant, "Reactivation de partenaire", ENTITE, partenaire.getId(), Map.of());
        return PartenaireDto.depuis(partenaire);
    }

    @Transactional
    public PartenaireDto supprimer(AuthenticatedUser appelant, UUID id) {
        Partenaire partenaire = trouverOuLever(id);
        partenaire.setStatut(StatutPartenaire.supprime);
        // EF-PRT-05 : "la suppression revoque tous ses tokens". Les donnees KYC deja
        // collectees restent conservees (propriete de la banque) - aucune suppression physique ici.
        credentialApiService.revoquerToutPour(id);
        auditService.enregistrer(appelant, "Suppression de partenaire", ENTITE, partenaire.getId(), Map.of());
        return PartenaireDto.depuis(partenaire);
    }

    /** @return le premier credential API genere (EF-PRT-02) si le partenaire est externe, sinon {@code null}. */
    private CredentialApiCreeDto creerLigneSousType(Partenaire partenaire) {
        if (partenaire.getCategorie() == CategoriePartenaire.externe) {
            PartenaireExterne sousType = new PartenaireExterne();
            sousType.setPartenaire(partenaire);
            partenaireExterneRepository.save(sousType);
            return credentialApiService.genererPremierCredential(sousType);
        }
        PartenaireInterne sousType = new PartenaireInterne();
        sousType.setPartenaire(partenaire);
        partenaireInterneRepository.save(sousType);
        return null;
    }

    private String genererCodePartenaire() {
        long sequence = partenaireRepository.prochaineValeurSequenceCode();
        return "PART-" + String.format("%06d", sequence);
    }

    private String resoudreLienPlateforme(CreatePartenaireRequest requete, String codePartenaire) {
        if (requete.lienPlateforme() != null && !requete.lienPlateforme().isBlank()) {
            return requete.lienPlateforme();
        }
        if (requete.modeIntegration() == ModeIntegration.cle_en_main) {
            return "https://plateforme.afrilandfirstbank.com/partenaire/" + codePartenaire;
        }
        return null;
    }

    private Partenaire trouverOuLever(UUID id) {
        return partenaireRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Partenaire introuvable : " + id));
    }
}
