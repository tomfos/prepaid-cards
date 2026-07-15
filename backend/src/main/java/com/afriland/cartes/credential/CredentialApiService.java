package com.afriland.cartes.credential;

import com.afriland.cartes.audit.AuditService;
import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.common.exception.RessourceIntrouvableException;
import com.afriland.cartes.credential.dto.CreerCredentialRequest;
import com.afriland.cartes.credential.dto.CredentialApiCreeDto;
import com.afriland.cartes.credential.dto.CredentialApiDto;
import com.afriland.cartes.notification.CanalNotification;
import com.afriland.cartes.notification.EvenementNotification;
import com.afriland.cartes.notification.NotificationService;
import com.afriland.cartes.partenaire.PartenaireExterne;
import com.afriland.cartes.partenaire.PartenaireExterneRepository;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CredentialApiService {

    private final CredentialApiRepository credentialApiRepository;
    private final PartenaireExterneRepository partenaireExterneRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;
    private final AuditService auditService;

    @Value("${app.credential.duree-validite-jours-defaut:365}")
    private int dureeValiditeJoursDefaut;

    @Value("${app.credential.periode-recouvrement-jours-defaut:7}")
    private int periodeRecouvrementJoursDefaut;

    /** Appele automatiquement par PartenaireService a l'onboarding d'un partenaire externe (EF-PRT-02). */
    @Transactional
    public CredentialApiCreeDto genererPremierCredential(PartenaireExterne partenaireExterne) {
        return creerCredential(partenaireExterne, EnvironnementCredential.production, dureeValiditeJoursDefaut);
    }

    @Transactional
    public CredentialApiCreeDto creerCredentialManuel(AuthenticatedUser appelant, UUID partenaireId, CreerCredentialRequest requete) {
        PartenaireExterne partenaireExterne = partenaireExterneRepository.findById(partenaireId)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Partenaire externe introuvable (verifiez que ce partenaire est bien de categorie EMF/FinTech) : " + partenaireId));
        int duree = requete.dureeValiditeJours() != null ? requete.dureeValiditeJours() : dureeValiditeJoursDefaut;
        CredentialApiCreeDto cree = creerCredential(partenaireExterne, requete.environnement(), duree);
        auditService.enregistrer(appelant, "Génération manuelle d'un credential API", "CREDENTIAL_API", partenaireId,
                Map.of("appId", cree.credential().appId(), "environnement", requete.environnement().name()));
        return cree;
    }

    @Transactional(readOnly = true)
    public Page<CredentialApiDto> listerPour(UUID partenaireId, Pageable pageable) {
        return credentialApiRepository.findByPartenaireExterne_Id(partenaireId, pageable)
                .map(this::rafraichirEtMapper);
    }

    /** EF-TOK-03 : nouveau secret/token ; l'ancien reste valide jusqu'a la fin de la periode de recouvrement. */
    @Transactional
    public CredentialApiCreeDto roter(AuthenticatedUser appelant, UUID partenaireId, UUID credentialId, Integer periodeRecouvrementJoursDemandee) {
        CredentialApi ancien = trouverDansPartenaire(partenaireId, credentialId);
        if (ancien.getStatut() == StatutCredential.revoque) {
            throw new IllegalStateException("Un credential revoque ne peut pas etre rote - generez-en un nouveau.");
        }

        int periodeRecouvrement = periodeRecouvrementJoursDemandee != null
                ? periodeRecouvrementJoursDemandee
                : periodeRecouvrementJoursDefaut;
        LocalDate finRecouvrement = LocalDate.now().plusDays(periodeRecouvrement);
        if (ancien.getDateExpiration().isAfter(finRecouvrement)) {
            ancien.setDateExpiration(finRecouvrement);
        }

        String ancienAppId = ancien.getAppId();
        CredentialApiCreeDto nouveau = creerCredential(ancien.getPartenaireExterne(), ancien.getEnvironnement(), dureeValiditeJoursDefaut);

        // EF-TOK-06 : toute operation sur un token doit etre journalisee avec l'identite de son auteur.
        auditService.enregistrer(appelant, "Rotation de credential API", "CREDENTIAL_API", partenaireId,
                Map.of("ancienAppId", ancienAppId, "nouvelAppId", nouveau.credential().appId(),
                        "periodeRecouvrementJours", periodeRecouvrement));

        return nouveau;
    }

    /** EF-PRT-05 : "la suppression revoque tous ses tokens" - no-op si le partenaire n'est pas de categorie externe. */
    @Transactional
    public void revoquerToutPour(UUID partenaireId) {
        credentialApiRepository.findByPartenaireExterne_IdAndStatutNot(partenaireId, StatutCredential.revoque)
                .forEach(credential -> {
                    credential.setStatut(StatutCredential.revoque);
                    credential.setDateRevocation(LocalDate.now());
                });
    }

    /** EF-TOK-04 : effet immediat - reservee au personnel de la banque (cf. controleur). */
    @Transactional
    public CredentialApiDto revoquer(AuthenticatedUser appelant, UUID partenaireId, UUID credentialId) {
        CredentialApi credential = trouverDansPartenaire(partenaireId, credentialId);
        if (credential.getStatut() == StatutCredential.revoque) {
            throw new IllegalStateException("Ce credential est deja revoque.");
        }
        credential.setStatut(StatutCredential.revoque);
        credential.setDateRevocation(LocalDate.now());

        notificationService.envoyer(
                credential.getPartenaireExterne().getPartenaire().getActeur(),
                EvenementNotification.token_revoque, CanalNotification.email, Map.of("appId", credential.getAppId()));

        auditService.enregistrer(appelant, "Révocation de credential API", "CREDENTIAL_API", partenaireId,
                Map.of("appId", credential.getAppId()));

        return CredentialApiDto.depuis(credential);
    }

    private CredentialApiCreeDto creerCredential(PartenaireExterne partenaireExterne, EnvironnementCredential environnement, int dureeValiditeJours) {
        String codePartenaire = partenaireExterne.getPartenaire().getCodePartenaire();
        String appId = CredentialGenerator.genererAppId(codePartenaire);
        String secret = CredentialGenerator.genererSecret(environnement);
        String token = CredentialGenerator.genererToken(environnement);

        CredentialApi credential = new CredentialApi();
        credential.setPartenaireExterne(partenaireExterne);
        credential.setAppId(appId);
        credential.setSecretHache(passwordEncoder.encode(secret));
        credential.setSecretApercu(CredentialGenerator.construireApercu(CredentialGenerator.prefixeSecret(environnement), secret));
        credential.setTokenHache(passwordEncoder.encode(token));
        credential.setTokenApercu(CredentialGenerator.construireApercu(CredentialGenerator.prefixeToken(environnement), token));
        credential.setDateEmission(LocalDate.now());
        credential.setDateExpiration(LocalDate.now().plusDays(dureeValiditeJours));
        credential.setStatut(StatutCredential.actif);
        credential.setEnvironnement(environnement);
        credentialApiRepository.save(credential);

        // NOTE : l'envoi par email du lien plateforme + identifiants (EF-PRT-02) sera
        // branche par le module Notifications.

        return new CredentialApiCreeDto(CredentialApiDto.depuis(credential), secret, token);
    }

    private CredentialApiDto rafraichirEtMapper(CredentialApi credential) {
        rafraichirStatutExpiration(credential);
        return CredentialApiDto.depuis(credential);
    }

    /** Transition paresseuse actif -> expire (pas de job planifie necessaire pour cette seule coherence de lecture). */
    private void rafraichirStatutExpiration(CredentialApi credential) {
        if (credential.getStatut() == StatutCredential.actif && !credential.getDateExpiration().isAfter(LocalDate.now())) {
            credential.setStatut(StatutCredential.expire);
        }
    }

    private CredentialApi trouverDansPartenaire(UUID partenaireId, UUID credentialId) {
        CredentialApi credential = credentialApiRepository.findById(credentialId)
                .orElseThrow(() -> new RessourceIntrouvableException("Credential introuvable : " + credentialId));
        if (!credential.getPartenaireExterne().getId().equals(partenaireId)) {
            throw new RessourceIntrouvableException("Credential introuvable : " + credentialId);
        }
        rafraichirStatutExpiration(credential);
        return credential;
    }
}
