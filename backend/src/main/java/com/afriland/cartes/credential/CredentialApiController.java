package com.afriland.cartes.credential;

import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.credential.dto.CreerCredentialRequest;
import com.afriland.cartes.credential.dto.CredentialApiCreeDto;
import com.afriland.cartes.credential.dto.CredentialApiDto;
import com.afriland.cartes.credential.dto.RoterCredentialRequest;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/partenaires/{partenaireId}/credentials")
@RequiredArgsConstructor
@Tag(name = "Credentials API / Tokens", description = "Cycle de vie des identifiants API partenaire : App ID, secret, token (EF-TOK)")
public class CredentialApiController {

    /** Lecture : banque (token.gerer ou partenaire.consulter_activite) OU le partenaire lui-meme. */
    private static final String AUTORISATION_LECTURE =
            "(hasAuthority('PERM_token.gerer') or hasAuthority('PERM_partenaire.consulter_activite')) and "
                    + "(@accesPartenaire.estUtilisateurInterne(authentication) or @accesPartenaire.estSoiMeme(#partenaireId, authentication))";

    /** Rotation : la banque OU le partenaire lui-meme peuvent "demander une rotation de token" (§8 du CDC). */
    private static final String AUTORISATION_ROTATION =
            "hasAuthority('PERM_token.gerer') and "
                    + "(@accesPartenaire.estUtilisateurInterne(authentication) or @accesPartenaire.estSoiMeme(#partenaireId, authentication))";

    /** Creation manuelle et revocation : reservees au personnel de la banque (§8 du CDC ne les liste pas cote partenaire). */
    private static final String AUTORISATION_BANQUE_SEULE =
            "hasAuthority('PERM_token.gerer') and @accesPartenaire.estUtilisateurInterne(authentication)";

    private final CredentialApiService credentialApiService;

    @PostMapping
    @PreAuthorize(AUTORISATION_BANQUE_SEULE)
    @Operation(summary = "Generer manuellement un credential API supplementaire (ex. environnement de test)")
    public ResponseEntity<CredentialApiCreeDto> creer(
            @AuthenticationPrincipal AuthenticatedUser appelant,
            @PathVariable UUID partenaireId, @Valid @RequestBody CreerCredentialRequest requete) {
        CredentialApiCreeDto cree = credentialApiService.creerCredentialManuel(appelant, partenaireId, requete);
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    @GetMapping
    @PreAuthorize(AUTORISATION_LECTURE)
    @Operation(summary = "Lister les credentials API d'un partenaire (App ID, statut, secret/token masques)")
    public PagedModel<CredentialApiDto> lister(
            @PathVariable UUID partenaireId,
            @PageableDefault(size = 20, sort = "dateEmission") Pageable pageable) {
        return new PagedModel<>(credentialApiService.listerPour(partenaireId, pageable));
    }

    @PostMapping("/{credentialId}/roter")
    @PreAuthorize(AUTORISATION_ROTATION)
    @Operation(summary = "Faire tourner un credential (EF-TOK-03) : nouveau secret/token, ancien invalide apres periode de recouvrement")
    public CredentialApiCreeDto roter(
            @AuthenticationPrincipal AuthenticatedUser appelant,
            @PathVariable UUID partenaireId, @PathVariable UUID credentialId,
            @Valid @RequestBody(required = false) RoterCredentialRequest requete) {
        Integer periode = requete != null ? requete.periodeRecouvrementJours() : null;
        return credentialApiService.roter(appelant, partenaireId, credentialId, periode);
    }

    @PostMapping("/{credentialId}/revoquer")
    @PreAuthorize(AUTORISATION_BANQUE_SEULE)
    @Operation(summary = "Revoquer immediatement un credential (EF-TOK-04)")
    public CredentialApiDto revoquer(
            @AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID partenaireId, @PathVariable UUID credentialId) {
        return credentialApiService.revoquer(appelant, partenaireId, credentialId);
    }
}
