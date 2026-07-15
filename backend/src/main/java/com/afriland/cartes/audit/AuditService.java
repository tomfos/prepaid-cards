package com.afriland.cartes.audit;

import com.afriland.cartes.acteur.Acteur;
import com.afriland.cartes.acteur.ActeurRepository;
import com.afriland.cartes.acteur.TypeActeur;
import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.common.exception.RessourceIntrouvableException;
import com.afriland.cartes.utilisateur.UtilisateurInterne;
import com.afriland.cartes.utilisateur.UtilisateurInterneRepository;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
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

/**
 * EF-ADM-03 : journalisation infalsifiable de toute action sensible, avec
 * l'identite de son auteur. Appelee explicitement par les autres modules
 * (meme parti pris que le module Notifications : appels directs plutot que
 * de l'AOP, pour rester greppable et lisible module par module).
 */
@Service
@RequiredArgsConstructor
public class AuditService {

    private final JournalAuditRepository journalAuditRepository;
    private final ActeurRepository acteurRepository;
    private final UtilisateurInterneRepository utilisateurInterneRepository;

    /** Pour une action realisee par un utilisateur authentifie (employe ou partenaire). */
    @Transactional
    public void enregistrer(
            AuthenticatedUser appelant, String action, String entiteConcernee, UUID partenaireIdConcerne, Map<String, Object> detail) {
        Acteur acteur = acteurRepository.getReferenceById(appelant.idActeurReel());
        enregistrerPourActeur(acteur, appelant.nomAffiche(), appelant.profil().name(), action, entiteConcernee, partenaireIdConcerne, detail);
    }

    /** Pour une action initiee par un client non authentifie (ex. soumission KYC publique) - l'acteur est le client lui-meme. */
    @Transactional
    public void enregistrerPourActeur(
            Acteur acteur, String nomAffiche, String profil, String action, String entiteConcernee,
            UUID partenaireIdConcerne, Map<String, Object> detail) {
        Map<String, Object> detailEnrichi = new LinkedHashMap<>(detail);
        detailEnrichi.put("auteur", nomAffiche);
        detailEnrichi.put("profil", profil);

        JournalAudit entree = new JournalAudit();
        entree.setActeur(acteur);
        entree.setAction(action);
        entree.setEntiteConcernee(entiteConcernee);
        entree.setHorodatage(OffsetDateTime.now());
        entree.setDetail(detailEnrichi);
        entree.setPartenaireId(partenaireIdConcerne);
        journalAuditRepository.save(entree);
    }

    @Transactional(readOnly = true)
    public Page<JournalAuditDto> lister(
            UUID acteurId, String entiteConcernee, UUID partenaireId, OffsetDateTime debut, OffsetDateTime fin, Pageable pageable) {

        Specification<JournalAudit> specification = Specification
                .where(JournalAuditSpecifications.acteurEgal(acteurId))
                .and(JournalAuditSpecifications.entiteEgale(entiteConcernee))
                .and(JournalAuditSpecifications.partenaireEgal(partenaireId))
                .and(JournalAuditSpecifications.periode(debut, fin));

        Page<JournalAudit> page = journalAuditRepository.findAll(specification, pageable);

        List<UUID> idsInterne = page.getContent().stream()
                .map(JournalAudit::getActeur)
                .filter(a -> a.getTypeActeur() == TypeActeur.utilisateur_interne)
                .map(Acteur::getId)
                .distinct()
                .toList();
        Map<UUID, String> rolesParActeur = utilisateurInterneRepository.findAllById(idsInterne).stream()
                .collect(Collectors.toMap(UtilisateurInterne::getId, u -> u.getRole().name()));

        return page.map(j -> JournalAuditDto.depuis(j, resoudreRoleAffiche(j.getActeur(), rolesParActeur)));
    }

    @Transactional(readOnly = true)
    public JournalAuditDto obtenir(UUID id) {
        JournalAudit entree = journalAuditRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Entree d'audit introuvable : " + id));
        Map<UUID, String> role = entree.getActeur().getTypeActeur() == TypeActeur.utilisateur_interne
                ? utilisateurInterneRepository.findById(entree.getActeur().getId())
                        .map(u -> Map.of(u.getId(), u.getRole().name())).orElse(Map.of())
                : Map.of();
        return JournalAuditDto.depuis(entree, resoudreRoleAffiche(entree.getActeur(), role));
    }

    private String resoudreRoleAffiche(Acteur acteur, Map<UUID, String> rolesParActeur) {
        return switch (acteur.getTypeActeur()) {
            case utilisateur_interne -> rolesParActeur.getOrDefault(acteur.getId(), "utilisateur_interne");
            case partenaire -> "partenaire";
            case client -> "client";
        };
    }
}
