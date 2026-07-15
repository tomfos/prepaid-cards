package com.afriland.cartes.utilisateur;

import com.afriland.cartes.acteur.Acteur;
import com.afriland.cartes.acteur.ActeurRepository;
import com.afriland.cartes.acteur.TypeActeur;
import com.afriland.cartes.audit.AuditService;
import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.common.exception.RessourceIntrouvableException;
import com.afriland.cartes.common.security.GenerateurMotDePasse;
import com.afriland.cartes.utilisateur.dto.CreateUtilisateurInterneRequest;
import com.afriland.cartes.utilisateur.dto.UtilisateurInterneCreeDto;
import com.afriland.cartes.utilisateur.dto.UtilisateurInterneDto;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UtilisateurInterneService {

    private static final String ENTITE = "UTILISATEUR_INTERNE";

    private final UtilisateurInterneRepository utilisateurInterneRepository;
    private final ActeurRepository acteurRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    @Transactional
    public UtilisateurInterneCreeDto creer(AuthenticatedUser appelant, CreateUtilisateurInterneRequest requete) {
        Acteur acteur = new Acteur();
        acteur.setNom(requete.nom());
        acteur.setTypeActeur(TypeActeur.utilisateur_interne);
        acteurRepository.save(acteur);

        String motDePasseTemporaire = GenerateurMotDePasse.genererMotDePasseTemporaire();

        UtilisateurInterne utilisateur = new UtilisateurInterne();
        utilisateur.setActeur(acteur);
        utilisateur.setIdentifiantAd(requete.identifiantAd());
        utilisateur.setEmail(requete.email());
        utilisateur.setRole(requete.role());
        utilisateur.setActif(true);
        utilisateur.setAgenceOuDirection(requete.agenceOuDirection());
        utilisateur.setMotDePasseHash(passwordEncoder.encode(motDePasseTemporaire));
        utilisateurInterneRepository.save(utilisateur);

        // NOTE : l'envoi de l'email de bienvenue avec ce mot de passe temporaire sera
        // branche par le module Notifications. En attendant le SSO AD reel (EF-ADM-01),
        // ce mot de passe local est le seul moyen de connexion de ce compte.

        auditService.enregistrer(appelant, "Création d'utilisateur interne", ENTITE, null,
                Map.of("identifiantAd", utilisateur.getIdentifiantAd(), "role", utilisateur.getRole().name()));

        return new UtilisateurInterneCreeDto(UtilisateurInterneDto.depuis(utilisateur), motDePasseTemporaire);
    }

    @Transactional(readOnly = true)
    public Page<UtilisateurInterneDto> lister(RoleUtilisateur role, Boolean actif, String recherche, Pageable pageable) {
        Specification<UtilisateurInterne> specification = Specification
                .where(UtilisateurInterneSpecifications.roleEgal(role))
                .and(UtilisateurInterneSpecifications.actifEgal(actif))
                .and(UtilisateurInterneSpecifications.rechercheTexte(recherche));
        return utilisateurInterneRepository.findAll(specification, pageable).map(UtilisateurInterneDto::depuis);
    }

    @Transactional(readOnly = true)
    public UtilisateurInterneDto obtenir(UUID id) {
        return UtilisateurInterneDto.depuis(trouverOuLever(id));
    }

    @Transactional
    public UtilisateurInterneDto changerRole(AuthenticatedUser appelant, UUID id, RoleUtilisateur role) {
        UtilisateurInterne utilisateur = trouverOuLever(id);
        RoleUtilisateur ancienRole = utilisateur.getRole();
        utilisateur.setRole(role);
        auditService.enregistrer(appelant, "Modification de rôle", ENTITE, null,
                Map.of("identifiantAd", utilisateur.getIdentifiantAd(), "ancienRole", ancienRole.name(), "nouveauRole", role.name()));
        return UtilisateurInterneDto.depuis(utilisateur);
    }

    @Transactional
    public UtilisateurInterneDto basculerActivation(AuthenticatedUser appelant, UUID id) {
        UtilisateurInterne utilisateur = trouverOuLever(id);
        utilisateur.setActif(!utilisateur.isActif());
        auditService.enregistrer(appelant, utilisateur.isActif() ? "Réactivation d'utilisateur" : "Désactivation d'utilisateur",
                ENTITE, null, Map.of("identifiantAd", utilisateur.getIdentifiantAd()));
        return UtilisateurInterneDto.depuis(utilisateur);
    }

    private UtilisateurInterne trouverOuLever(UUID id) {
        return utilisateurInterneRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur interne introuvable : " + id));
    }
}
