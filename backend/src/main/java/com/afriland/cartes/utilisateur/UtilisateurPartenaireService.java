package com.afriland.cartes.utilisateur;

import com.afriland.cartes.audit.AuditService;
import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.common.exception.RessourceIntrouvableException;
import com.afriland.cartes.common.security.GenerateurMotDePasse;
import com.afriland.cartes.partenaire.Partenaire;
import com.afriland.cartes.partenaire.PartenaireRepository;
import com.afriland.cartes.utilisateur.dto.InviterUtilisateurPartenaireRequest;
import com.afriland.cartes.utilisateur.dto.UtilisateurPartenaireCreeDto;
import com.afriland.cartes.utilisateur.dto.UtilisateurPartenaireDto;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UtilisateurPartenaireService {

    private static final String ENTITE = "UTILISATEUR_PARTENAIRE";

    private final UtilisateurPartenaireRepository utilisateurPartenaireRepository;
    private final PartenaireRepository partenaireRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    @Transactional
    public UtilisateurPartenaireCreeDto inviter(AuthenticatedUser appelant, UUID partenaireId, InviterUtilisateurPartenaireRequest requete) {
        Partenaire partenaire = partenaireRepository.findById(partenaireId)
                .orElseThrow(() -> new RessourceIntrouvableException("Partenaire introuvable : " + partenaireId));

        String motDePasseTemporaire = GenerateurMotDePasse.genererMotDePasseTemporaire();

        UtilisateurPartenaire utilisateur = new UtilisateurPartenaire();
        utilisateur.setPartenaire(partenaire);
        utilisateur.setNom(requete.nom());
        utilisateur.setEmail(requete.email());
        utilisateur.setRole(requete.role());
        utilisateur.setActif(true);
        utilisateur.setMotDePasseHash(passwordEncoder.encode(motDePasseTemporaire));
        utilisateurPartenaireRepository.save(utilisateur);

        // NOTE : l'envoi de l'email d'invitation (lien + mot de passe temporaire)
        // sera branche par le module Notifications (aucun EvenementNotification dedie n'existe).

        auditService.enregistrer(appelant, "Invitation d'utilisateur partenaire", ENTITE, partenaireId,
                Map.of("email", utilisateur.getEmail(), "role", utilisateur.getRole().name()));

        return new UtilisateurPartenaireCreeDto(UtilisateurPartenaireDto.depuis(utilisateur), motDePasseTemporaire);
    }

    @Transactional(readOnly = true)
    public Page<UtilisateurPartenaireDto> listerPour(UUID partenaireId, Pageable pageable) {
        return utilisateurPartenaireRepository.findByPartenaire_Id(partenaireId, pageable).map(UtilisateurPartenaireDto::depuis);
    }

    @Transactional
    public UtilisateurPartenaireDto changerRole(AuthenticatedUser appelant, UUID partenaireId, UUID utilisateurId, RoleUtilisateurPartenaire role) {
        UtilisateurPartenaire utilisateur = trouverDansPartenaire(partenaireId, utilisateurId);
        utilisateur.setRole(role);
        auditService.enregistrer(appelant, "Modification de rôle (partenaire)", ENTITE, partenaireId,
                Map.of("email", utilisateur.getEmail(), "nouveauRole", role.name()));
        return UtilisateurPartenaireDto.depuis(utilisateur);
    }

    @Transactional
    public UtilisateurPartenaireDto basculerActivation(AuthenticatedUser appelant, UUID partenaireId, UUID utilisateurId) {
        UtilisateurPartenaire utilisateur = trouverDansPartenaire(partenaireId, utilisateurId);
        utilisateur.setActif(!utilisateur.isActif());
        auditService.enregistrer(appelant,
                utilisateur.isActif() ? "Réactivation d'utilisateur partenaire" : "Désactivation d'utilisateur partenaire",
                ENTITE, partenaireId, Map.of("email", utilisateur.getEmail()));
        return UtilisateurPartenaireDto.depuis(utilisateur);
    }

    /** Verifie que l'utilisateur appartient bien au partenaire de l'URL (cloisonnement au niveau ligne). */
    private UtilisateurPartenaire trouverDansPartenaire(UUID partenaireId, UUID utilisateurId) {
        UtilisateurPartenaire utilisateur = utilisateurPartenaireRepository.findById(utilisateurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur partenaire introuvable : " + utilisateurId));
        if (!utilisateur.getPartenaire().getId().equals(partenaireId)) {
            throw new RessourceIntrouvableException("Utilisateur partenaire introuvable : " + utilisateurId);
        }
        return utilisateur;
    }
}
