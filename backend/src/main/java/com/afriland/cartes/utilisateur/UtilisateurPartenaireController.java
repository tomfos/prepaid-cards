package com.afriland.cartes.utilisateur;

import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.utilisateur.dto.ChangerRolePartenaireRequest;
import com.afriland.cartes.utilisateur.dto.InviterUtilisateurPartenaireRequest;
import com.afriland.cartes.utilisateur.dto.UtilisateurPartenaireCreeDto;
import com.afriland.cartes.utilisateur.dto.UtilisateurPartenaireDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/partenaires/{partenaireId}/utilisateurs")
@RequiredArgsConstructor
@Tag(name = "Utilisateurs partenaire", description = "Membres de l'espace web d'un partenaire (§8 du CDC)")
public class UtilisateurPartenaireController {

    /** Banque (gestion globale) OU l'espace du partenaire lui-meme (self-service, EF-PRT-06). */
    private static final String AUTORISATION_GESTION =
            "hasAuthority('PERM_partenaire.gerer') or "
                    + "(hasAuthority('PERM_utilisateur.gerer') and @accesPartenaire.estSoiMeme(#partenaireId, authentication))";

    private static final String AUTORISATION_LECTURE =
            "hasAnyAuthority('PERM_partenaire.gerer', 'PERM_partenaire.consulter_activite') or "
                    + "@accesPartenaire.estSoiMeme(#partenaireId, authentication)";

    private final UtilisateurPartenaireService utilisateurPartenaireService;

    @PostMapping
    @PreAuthorize(AUTORISATION_GESTION)
    @Operation(summary = "Inviter un utilisateur dans l'espace du partenaire")
    public ResponseEntity<UtilisateurPartenaireCreeDto> inviter(
            @AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID partenaireId,
            @Valid @RequestBody InviterUtilisateurPartenaireRequest requete) {
        UtilisateurPartenaireCreeDto cree = utilisateurPartenaireService.inviter(appelant, partenaireId, requete);
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    @GetMapping
    @PreAuthorize(AUTORISATION_LECTURE)
    @Operation(summary = "Lister les utilisateurs de l'espace du partenaire")
    public PagedModel<UtilisateurPartenaireDto> lister(
            @PathVariable UUID partenaireId,
            @PageableDefault(size = 20, sort = "nom") Pageable pageable) {
        return new PagedModel<>(utilisateurPartenaireService.listerPour(partenaireId, pageable));
    }

    @PatchMapping("/{utilisateurId}/role")
    @PreAuthorize(AUTORISATION_GESTION)
    @Operation(summary = "Changer le role d'un utilisateur partenaire")
    public UtilisateurPartenaireDto changerRole(
            @AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID partenaireId, @PathVariable UUID utilisateurId,
            @Valid @RequestBody ChangerRolePartenaireRequest requete) {
        return utilisateurPartenaireService.changerRole(appelant, partenaireId, utilisateurId, requete.role());
    }

    @PostMapping("/{utilisateurId}/basculer-activation")
    @PreAuthorize(AUTORISATION_GESTION)
    @Operation(summary = "Activer/desactiver un utilisateur partenaire")
    public UtilisateurPartenaireDto basculerActivation(
            @AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID partenaireId, @PathVariable UUID utilisateurId) {
        return utilisateurPartenaireService.basculerActivation(appelant, partenaireId, utilisateurId);
    }
}
