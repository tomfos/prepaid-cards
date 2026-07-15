package com.afriland.cartes.partenaire;

import com.afriland.cartes.auth.security.AuthenticatedUser;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Regle de cloisonnement (EF-PRT-06) utilisee en {@code @PreAuthorize} : un
 * utilisateur de l'espace partenaire ne peut consulter que son propre
 * partenaire, jamais celui d'un autre.
 */
@Component("accesPartenaire")
public class AccesPartenaireEvaluator {

    public boolean estSoiMeme(UUID partenaireId, Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser utilisateur)) {
            return false;
        }
        return utilisateur.estUnPartenaire() && partenaireId.equals(utilisateur.partenaireId());
    }

    /** Utilise pour reserver certaines actions (ex. revocation de credential) au personnel de la banque. */
    public boolean estUtilisateurInterne(Authentication authentication) {
        return authentication != null
                && authentication.getPrincipal() instanceof AuthenticatedUser utilisateur
                && !utilisateur.estUnPartenaire();
    }
}
