package com.afriland.cartes.notification;

import com.afriland.cartes.acteur.Acteur;
import com.afriland.cartes.acteur.ActeurRepository;
import com.afriland.cartes.audit.AuditService;
import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.common.exception.RessourceIntrouvableException;
import com.afriland.cartes.notification.dto.EnvoyerNotificationManuelleRequest;
import com.afriland.cartes.notification.dto.NotificationDto;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * EF-NOT : centre de notifications multicanal. Aucun fournisseur email/SMS
 * reel n'est integre (hors perimetre) - l'envoi est simule (statut "envoyee"
 * immediat) plutot que mis en file d'attente asynchrone (EF-NOT-06 decrit un
 * vrai broker de messages, absent de ce projet).
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final GabaritNotificationRepository gabaritRepository;
    private final ActeurRepository acteurRepository;
    private final AuditService auditService;

    /** Appelee par les autres modules metier (KYC, Cartes, Commandes, Partenaires, Credentials). */
    @Transactional
    public NotificationDto envoyer(Acteur destinataire, EvenementNotification evenement, CanalNotification canal, Map<String, String> variables) {
        String message = construireMessage(evenement, canal, variables);

        Notification notification = new Notification();
        notification.setDestinataire(destinataire);
        notification.setEvenement(evenement);
        notification.setCanal(canal);
        notification.setMessage(message);
        notification.setStatutEnvoi(StatutEnvoiNotification.envoyee);
        notification.setHorodatage(OffsetDateTime.now());
        notification.setLu(false);
        notificationRepository.save(notification);

        return NotificationDto.depuis(notification);
    }

    /** §8 : envoi manuel par un gestionnaire/admin habilite. */
    @Transactional
    public NotificationDto envoyerManuel(AuthenticatedUser appelant, EnvoyerNotificationManuelleRequest requete) {
        Acteur destinataire = acteurRepository.findById(requete.destinataireId())
                .orElseThrow(() -> new RessourceIntrouvableException("Destinataire introuvable : " + requete.destinataireId()));
        NotificationDto envoyee = envoyer(destinataire, EvenementNotification.message_manuel, requete.canal(), Map.of("message", requete.message()));
        auditService.enregistrer(appelant, "Envoi de notification manuelle", "NOTIFICATION", null,
                Map.of("destinataireId", requete.destinataireId().toString(), "canal", requete.canal().name()));
        return envoyee;
    }

    @Transactional(readOnly = true)
    public Page<NotificationDto> lister(
            UUID destinataireId, CanalNotification canal, EvenementNotification evenement,
            StatutEnvoiNotification statut, Pageable pageable) {
        Specification<Notification> specification = Specification
                .where(NotificationSpecifications.destinataireEgal(destinataireId))
                .and(NotificationSpecifications.canalEgal(canal))
                .and(NotificationSpecifications.evenementEgal(evenement))
                .and(NotificationSpecifications.statutEnvoiEgal(statut));
        return notificationRepository.findAll(specification, pageable).map(NotificationDto::depuis);
    }

    /** Boite de reception personnelle : un employe voit son propre acteur, un partenaire voit celui de son entreprise. */
    @Transactional(readOnly = true)
    public Page<NotificationDto> listerLesMiennes(AuthenticatedUser appelant, Pageable pageable) {
        UUID destinataireId = appelant.estUnPartenaire() ? appelant.partenaireId() : appelant.acteurId();
        Specification<Notification> specification = NotificationSpecifications.destinataireEgal(destinataireId);
        return notificationRepository.findAll(specification, pageable).map(NotificationDto::depuis);
    }

    @Transactional
    public NotificationDto marquerLue(AuthenticatedUser appelant, UUID id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Notification introuvable : " + id));

        UUID destinataireId = appelant.estUnPartenaire() ? appelant.partenaireId() : appelant.acteurId();
        if (!notification.getDestinataire().getId().equals(destinataireId)) {
            throw new RessourceIntrouvableException("Notification introuvable : " + id);
        }

        notification.setLu(true);
        return NotificationDto.depuis(notification);
    }

    private String construireMessage(EvenementNotification evenement, CanalNotification canal, Map<String, String> variables) {
        String modele = gabaritRepository.findByEvenementAndCanalAndActifTrue(evenement, canal)
                .map(GabaritNotification::getCorps)
                .orElseGet(() -> messageParDefaut(evenement));
        return GabaritRenderer.rendre(modele, variables);
    }

    private String messageParDefaut(EvenementNotification evenement) {
        return switch (evenement) {
            case dossier_soumis -> "Votre dossier {{reference}} a bien ete recu.";
            case dossier_rejete -> "Votre dossier {{reference}} necessite une correction : {{motif}}.";
            case paiement_recu -> "Votre paiement a ete recu et rattache a votre dossier.";
            case recu_sara_a_verifier -> "Votre recu de paiement SARA est en attente de verification.";
            case carte_activee -> "Votre carte prepayee a ete activee avec succes.";
            case commande_traitee -> "Votre commande de {{quantite}} cartes a ete livree.";
            case token_expiration -> "Un de vos credentials API ({{appId}}) arrive prochainement a expiration.";
            case token_revoque -> "Le credential API {{appId}} a ete revoque.";
            case partenaire_suspendu -> "Votre acces a ete suspendu par Afriland First Bank.";
            case echec_rapatriement -> "Echec du rapatriement d'un document vers le NAS - nouvelle tentative programmee.";
            case message_manuel -> "{{message}}";
        };
    }
}
