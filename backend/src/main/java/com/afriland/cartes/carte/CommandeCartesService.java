package com.afriland.cartes.carte;

import com.afriland.cartes.audit.AuditService;
import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.carte.dto.CommandeCartesDto;
import com.afriland.cartes.carte.dto.CreateCommandeRequest;
import com.afriland.cartes.common.exception.RessourceIntrouvableException;
import com.afriland.cartes.notification.CanalNotification;
import com.afriland.cartes.notification.EvenementNotification;
import com.afriland.cartes.notification.NotificationService;
import com.afriland.cartes.partenaire.Partenaire;
import com.afriland.cartes.partenaire.PartenaireRepository;
import java.time.LocalDate;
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

@Service
@RequiredArgsConstructor
public class CommandeCartesService {

    private final CommandeCartesRepository commandeCartesRepository;
    private final CarteRepository carteRepository;
    private final PartenaireRepository partenaireRepository;
    private final NotificationService notificationService;
    private final AuditService auditService;

    /** EF-CRT-05 : un partenaire commande un lot de cartes pour lui-meme. */
    @Transactional
    public CommandeCartesDto creer(AuthenticatedUser appelant, CreateCommandeRequest requete) {
        if (!appelant.estUnPartenaire()) {
            throw new IllegalStateException("Seul un partenaire peut passer une commande de cartes.");
        }
        Partenaire partenaire = partenaireRepository.findById(appelant.partenaireId())
                .orElseThrow(() -> new RessourceIntrouvableException("Partenaire introuvable : " + appelant.partenaireId()));

        CommandeCartes commande = new CommandeCartes();
        commande.setPartenaire(partenaire);
        commande.setQuantite(requete.quantite());
        commande.setDateCommande(LocalDate.now());
        commande.setStatut(StatutCommande.en_cours);
        commandeCartesRepository.save(commande);

        auditService.enregistrer(appelant, "Commande de cartes", "COMMANDE_CARTES", partenaire.getId(),
                Map.of("quantite", requete.quantite()));

        return CommandeCartesDto.depuis(commande, 0, 0);
    }

    @Transactional
    public CommandeCartesDto livrer(AuthenticatedUser appelant, UUID id) {
        CommandeCartes commande = trouverOuLever(id);
        if (commande.getStatut() != StatutCommande.en_cours) {
            throw new IllegalStateException("Seule une commande en cours peut etre marquee comme livree.");
        }
        commande.setStatut(StatutCommande.livree);

        notificationService.envoyer(
                commande.getPartenaire().getActeur(), EvenementNotification.commande_traitee, CanalNotification.email,
                Map.of("quantite", String.valueOf(commande.getQuantite())));

        auditService.enregistrer(appelant, "Livraison de commande de cartes", "COMMANDE_CARTES", commande.getPartenaire().getId(),
                Map.of("quantite", commande.getQuantite()));

        return mapper(commande);
    }

    @Transactional
    public CommandeCartesDto annuler(AuthenticatedUser appelant, UUID id) {
        CommandeCartes commande = trouverOuLever(id);
        verifierCloisonnement(appelant, commande);
        if (commande.getStatut() != StatutCommande.en_cours) {
            throw new IllegalStateException("Seule une commande en cours peut etre annulee.");
        }
        commande.setStatut(StatutCommande.annulee);
        auditService.enregistrer(appelant, "Annulation de commande de cartes", "COMMANDE_CARTES", commande.getPartenaire().getId(),
                Map.of());
        return mapper(commande);
    }

    @Transactional(readOnly = true)
    public Page<CommandeCartesDto> lister(
            AuthenticatedUser appelant, UUID partenaireIdDemande, StatutCommande statut, Pageable pageable) {

        UUID partenaireIdEffectif = appelant.estUnPartenaire() ? appelant.partenaireId() : partenaireIdDemande;

        Specification<CommandeCartes> specification = Specification
                .where(CommandeCartesSpecifications.partenaireEgal(partenaireIdEffectif))
                .and(CommandeCartesSpecifications.statutEgal(statut));

        Page<CommandeCartes> page = commandeCartesRepository.findAll(specification, pageable);

        List<UUID> ids = page.getContent().stream().map(CommandeCartes::getId).toList();
        Map<UUID, List<Carte>> cartesParCommande = carteRepository.findByCommande_IdIn(ids).stream()
                .collect(Collectors.groupingBy(c -> c.getCommande().getId()));

        return page.map(cmd -> mapperAvecCartes(cmd, cartesParCommande.getOrDefault(cmd.getId(), List.of())));
    }

    @Transactional(readOnly = true)
    public CommandeCartesDto obtenir(AuthenticatedUser appelant, UUID id) {
        CommandeCartes commande = trouverOuLever(id);
        verifierCloisonnement(appelant, commande);
        return mapper(commande);
    }

    private CommandeCartesDto mapper(CommandeCartes commande) {
        return mapperAvecCartes(commande, carteRepository.findByCommande_IdIn(List.of(commande.getId())));
    }

    private CommandeCartesDto mapperAvecCartes(CommandeCartes commande, List<Carte> cartes) {
        long vendues = cartes.stream().filter(c -> c.getDossier() != null).count();
        long activees = cartes.stream().filter(c -> c.getStatut() == StatutCarte.activee).count();
        return CommandeCartesDto.depuis(commande, vendues, activees);
    }

    /** Un partenaire ne peut agir que sur ses propres commandes (EF-PRT-06). */
    private void verifierCloisonnement(AuthenticatedUser appelant, CommandeCartes commande) {
        if (appelant.estUnPartenaire() && !commande.getPartenaire().getId().equals(appelant.partenaireId())) {
            throw new RessourceIntrouvableException("Commande introuvable : " + commande.getId());
        }
    }

    private CommandeCartes trouverOuLever(UUID id) {
        return commandeCartesRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Commande introuvable : " + id));
    }
}
