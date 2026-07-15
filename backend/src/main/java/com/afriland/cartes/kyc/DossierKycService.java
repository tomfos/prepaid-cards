package com.afriland.cartes.kyc;

import com.afriland.cartes.acteur.Acteur;
import com.afriland.cartes.acteur.ActeurRepository;
import com.afriland.cartes.acteur.TypeActeur;
import com.afriland.cartes.audit.AuditService;
import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.common.exception.RessourceIntrouvableException;
import com.afriland.cartes.kyc.dto.DossierKycDto;
import com.afriland.cartes.kyc.dto.DossierKycPublicDto;
import com.afriland.cartes.kyc.dto.SoumettreDossierRequest;
import com.afriland.cartes.kyc.storage.DocumentStoragePort;
import com.afriland.cartes.kyc.storage.ResultatStockage;
import com.afriland.cartes.kyc.storage.StockageDocumentException;
import com.afriland.cartes.notification.CanalNotification;
import com.afriland.cartes.notification.EvenementNotification;
import com.afriland.cartes.notification.NotificationService;
import com.afriland.cartes.partenaire.Partenaire;
import com.afriland.cartes.partenaire.PartenaireRepository;
import com.afriland.cartes.partenaire.StatutPartenaire;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class DossierKycService {

    private final DossierKycRepository dossierKycRepository;
    private final DossierKycHistoriqueRepository historiqueRepository;
    private final DocumentRepository documentRepository;
    private final ClientRepository clientRepository;
    private final ActeurRepository acteurRepository;
    private final PartenaireRepository partenaireRepository;
    private final DocumentStoragePort documentStoragePort;
    private final CartePourDossierPort cartePourDossierPort;
    private final NotificationService notificationService;
    private final AuditService auditService;

    /** EF-KYC-01 a EF-KYC-06 : saisie KYC + depot immediat des documents (endpoint public, sans authentification). */
    @Transactional
    public DossierKycDto soumettre(
            SoumettreDossierRequest requete, MultipartFile selfie, MultipartFile cniRecto, MultipartFile cniVerso) {

        if (estVide(selfie) && estVide(cniRecto) && estVide(cniVerso)) {
            throw new IllegalArgumentException("Au moins un document (selfie, CNI recto ou CNI verso) est obligatoire.");
        }

        Partenaire partenaire = partenaireRepository.findById(requete.partenaireId())
                .orElseThrow(() -> new RessourceIntrouvableException("Partenaire introuvable : " + requete.partenaireId()));
        if (partenaire.getStatut() != StatutPartenaire.actif) {
            throw new IllegalStateException("Ce partenaire n'est plus actif : la souscription ne peut pas etre rattachee a son canal.");
        }

        Client client = trouverOuCreerClient(requete);

        String reference = genererReference();
        OffsetDateTime maintenant = OffsetDateTime.now();

        DossierKyc dossier = new DossierKyc();
        dossier.setReference(reference);
        dossier.setStatut(StatutDossier.soumis);
        dossier.setDateSoumission(maintenant);
        dossier.setCanalOrigine(requete.canalOrigine());
        dossier.setClient(client);
        dossier.setPartenaire(partenaire);
        dossierKycRepository.save(dossier);

        enregistrerDocumentSiPresent(dossier, partenaire.getCodePartenaire(), reference, TypeDocument.selfie, selfie);
        enregistrerDocumentSiPresent(dossier, partenaire.getCodePartenaire(), reference, TypeDocument.cni_recto, cniRecto);
        enregistrerDocumentSiPresent(dossier, partenaire.getCodePartenaire(), reference, TypeDocument.cni_verso, cniVerso);

        ajouterHistorique(dossier, StatutDossier.soumis, requete.prenom() + " " + requete.nom());

        Map<String, String> variables = Map.of("reference", reference);
        notificationService.envoyer(client.getActeur(), EvenementNotification.dossier_soumis, CanalNotification.in_app, variables);
        notificationService.envoyer(client.getActeur(), EvenementNotification.dossier_soumis, CanalNotification.email, variables);

        // Endpoint public, sans utilisateur authentifie : l'acteur de l'entree d'audit est le client lui-meme.
        auditService.enregistrerPourActeur(client.getActeur(), requete.prenom() + " " + requete.nom(), "client",
                "Soumission de dossier KYC", "DOSSIER_KYC", partenaire.getId(),
                Map.of("reference", reference, "canalOrigine", requete.canalOrigine().name()));

        return mapper(dossier);
    }

    @Transactional(readOnly = true)
    public DossierKycPublicDto suivreParReference(String reference) {
        DossierKyc dossier = dossierKycRepository.findByReferenceIgnoreCase(reference.trim())
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun dossier ne correspond a cette reference."));
        String panMasque = cartePourDossierPort.rechercherParDossier(dossier.getId())
                .map(c -> c.panBloc1() + " **** **** " + c.panBloc4())
                .orElse(null);
        return DossierKycPublicDto.depuis(
                dossier, historiqueRepository.findByDossier_IdOrderByHorodatageAsc(dossier.getId()), panMasque);
    }

    /** Appele par le module Cartes a l'activation d'une carte (EF-CRT-01/02). */
    @Transactional
    public void marquerActive(UUID dossierId, String auteur) {
        DossierKyc dossier = trouverOuLever(dossierId);
        dossier.setStatut(StatutDossier.active);
        ajouterHistorique(dossier, StatutDossier.active, auteur);
    }

    /**
     * @param partenaireIdDemande filtre optionnel ; ignore et remplace par le partenaire de l'appelant
     *                            si celui-ci n'a pas la vision globale (cloisonnement, EF-PRT-06).
     */
    @Transactional(readOnly = true)
    public Page<DossierKycDto> lister(
            AuthenticatedUser appelant, UUID partenaireIdDemande, StatutDossier statut, String recherche, Pageable pageable) {

        UUID partenaireIdEffectif = appelant.estUnPartenaire() ? appelant.partenaireId() : partenaireIdDemande;

        Specification<DossierKyc> specification = Specification
                .where(DossierKycSpecifications.partenaireEgal(partenaireIdEffectif))
                .and(DossierKycSpecifications.statutEgal(statut))
                .and(DossierKycSpecifications.rechercheTexte(recherche));

        Page<DossierKyc> page = dossierKycRepository.findAll(specification, pageable);

        List<UUID> ids = page.getContent().stream().map(DossierKyc::getId).toList();
        Map<UUID, List<Document>> documentsParDossier = documentRepository.findByDossier_IdIn(ids).stream()
                .collect(Collectors.groupingBy(d -> d.getDossier().getId()));
        Map<UUID, List<DossierKycHistorique>> historiqueParDossier = historiqueRepository.findByDossier_IdInOrderByHorodatageAsc(ids).stream()
                .collect(Collectors.groupingBy(h -> h.getDossier().getId()));

        return page.map(d -> DossierKycDto.depuis(
                d,
                documentsParDossier.getOrDefault(d.getId(), List.of()),
                historiqueParDossier.getOrDefault(d.getId(), List.of())));
    }

    @Transactional(readOnly = true)
    public DossierKycDto obtenir(AuthenticatedUser appelant, UUID id) {
        DossierKyc dossier = trouverOuLever(id);
        verifierCloisonnement(appelant, dossier);
        return mapper(dossier);
    }

    /** EF-KYC : rejet d'un dossier par un profil habilite (permission kyc.rejeter). */
    @Transactional
    public DossierKycDto rejeter(AuthenticatedUser appelant, UUID id, String motif) {
        DossierKyc dossier = trouverOuLever(id);
        verifierCloisonnement(appelant, dossier);

        if (dossier.getStatut() == StatutDossier.rejete) {
            throw new IllegalStateException("Ce dossier est deja rejete.");
        }
        if (dossier.getStatut() == StatutDossier.active) {
            throw new IllegalStateException("Un dossier dont la carte est deja activee ne peut plus etre rejete.");
        }

        dossier.setStatut(StatutDossier.rejete);
        dossier.setMotifRejet(motif);
        ajouterHistorique(dossier, StatutDossier.rejete, appelant.nomAffiche());

        notificationService.envoyer(
                dossier.getClient().getActeur(), EvenementNotification.dossier_rejete, CanalNotification.email,
                Map.of("reference", dossier.getReference(), "motif", motif));

        auditService.enregistrer(appelant, "Rejet de dossier KYC", "DOSSIER_KYC", dossier.getPartenaire().getId(),
                Map.of("reference", dossier.getReference(), "motif", motif));

        return mapper(dossier);
    }

    @Transactional(readOnly = true)
    public byte[] telechargerDocument(AuthenticatedUser appelant, UUID dossierId, UUID documentId) {
        DossierKyc dossier = trouverOuLever(dossierId);
        verifierCloisonnement(appelant, dossier);
        Document document = documentRepository.findById(documentId)
                .filter(d -> d.getDossier().getId().equals(dossierId))
                .orElseThrow(() -> new RessourceIntrouvableException("Document introuvable : " + documentId));
        return documentStoragePort.lire(document.getUriMinio());
    }

    private Client trouverOuCreerClient(SoumettreDossierRequest requete) {
        return clientRepository.findByNumeroCni(requete.numeroCni())
                .map(client -> {
                    client.getActeur().setNom(requete.nom());
                    client.setPrenom(requete.prenom());
                    client.setTelephone(requete.telephone());
                    client.setEmail(requete.email());
                    return client;
                })
                .orElseGet(() -> creerClient(requete));
    }

    private Client creerClient(SoumettreDossierRequest requete) {
        Acteur acteur = new Acteur();
        acteur.setNom(requete.nom());
        acteur.setTypeActeur(TypeActeur.client);
        acteurRepository.save(acteur);

        Client client = new Client();
        client.setActeur(acteur);
        client.setPrenom(requete.prenom());
        client.setNumeroCni(requete.numeroCni());
        client.setTelephone(requete.telephone());
        client.setEmail(requete.email());
        clientRepository.save(client);
        return client;
    }

    private void enregistrerDocumentSiPresent(
            DossierKyc dossier, String codePartenaire, String reference, TypeDocument type, MultipartFile fichier) {
        if (estVide(fichier)) {
            return;
        }
        byte[] contenu;
        try {
            contenu = fichier.getBytes();
        } catch (IOException e) {
            throw new StockageDocumentException("Impossible de lire le fichier envoye pour " + type + ".", e);
        }

        ResultatStockage resultat = documentStoragePort.enregistrer(codePartenaire, reference, type, contenu);

        Document document = new Document();
        document.setDossier(dossier);
        document.setType(type);
        document.setUriMinio(resultat.uri());
        document.setEmpreinte(resultat.empreinteSha256());
        document.setStatutRapatriement(StatutRapatriement.en_attente);
        document.setDateDepot(OffsetDateTime.now());
        document.setTailleKo((int) Math.ceil(resultat.tailleOctets() / 1024.0));
        document.setBucket(resultat.bucket());
        documentRepository.save(document);
    }

    private void ajouterHistorique(DossierKyc dossier, StatutDossier statut, String auteur) {
        DossierKycHistorique entree = new DossierKycHistorique();
        entree.setDossier(dossier);
        entree.setStatut(statut);
        entree.setHorodatage(OffsetDateTime.now());
        entree.setAuteur(auteur);
        historiqueRepository.save(entree);
    }

    private String genererReference() {
        long sequence = dossierKycRepository.prochaineValeurSequenceReference();
        return "KYC-" + Year.now().getValue() + "-" + String.format("%06d", sequence);
    }

    private boolean estVide(MultipartFile fichier) {
        return fichier == null || fichier.isEmpty();
    }

    /** Un utilisateur partenaire ne peut agir/consulter que les dossiers de son propre partenaire (EF-PRT-06). */
    private void verifierCloisonnement(AuthenticatedUser appelant, DossierKyc dossier) {
        if (appelant.estUnPartenaire() && !dossier.getPartenaire().getId().equals(appelant.partenaireId())) {
            throw new RessourceIntrouvableException("Dossier KYC introuvable : " + dossier.getId());
        }
    }

    private DossierKycDto mapper(DossierKyc dossier) {
        return DossierKycDto.depuis(
                dossier,
                documentRepository.findByDossier_Id(dossier.getId()),
                historiqueRepository.findByDossier_IdOrderByHorodatageAsc(dossier.getId()));
    }

    private DossierKyc trouverOuLever(UUID id) {
        return dossierKycRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Dossier KYC introuvable : " + id));
    }
}
