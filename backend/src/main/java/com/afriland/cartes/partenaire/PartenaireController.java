package com.afriland.cartes.partenaire;

import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.partenaire.dto.CreatePartenaireRequest;
import com.afriland.cartes.partenaire.dto.PartenaireCreeDto;
import com.afriland.cartes.partenaire.dto.PartenaireDto;
import com.afriland.cartes.partenaire.dto.UpdatePartenaireRequest;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/partenaires")
@RequiredArgsConstructor
@Tag(name = "Partenaires", description = "Onboarding et gestion des partenaires distributeurs (EMF, FinTech, agences) - EF-PRT")
public class PartenaireController {

    private final PartenaireService partenaireService;

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_partenaire.gerer')")
    @Operation(summary = "Onboarder un nouveau partenaire (EF-PRT-01/02) - genere aussi le premier credential API si externe")
    public ResponseEntity<PartenaireCreeDto> creer(
            @AuthenticationPrincipal AuthenticatedUser appelant, @Valid @RequestBody CreatePartenaireRequest requete) {
        PartenaireCreeDto cree = partenaireService.creer(appelant, requete);
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERM_partenaire.gerer', 'PERM_partenaire.consulter_activite')")
    @Operation(summary = "Lister les partenaires (filtrable par statut/type, recherche libre, pagine)")
    public PagedModel<PartenaireDto> lister(
            @RequestParam(required = false) StatutPartenaire statut,
            @RequestParam(required = false) TypePartenaire type,
            @RequestParam(required = false) String recherche,
            @PageableDefault(size = 20, sort = "raisonSociale") Pageable pageable) {
        return new PagedModel<>(partenaireService.lister(statut, type, recherche, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PERM_partenaire.gerer', 'PERM_partenaire.consulter_activite') "
            + "or @accesPartenaire.estSoiMeme(#id, authentication)")
    @Operation(summary = "Detail d'un partenaire")
    public PartenaireDto obtenir(@PathVariable UUID id) {
        return partenaireService.obtenir(id);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_partenaire.gerer')")
    @Operation(summary = "Modifier les informations d'un partenaire (modification partielle)")
    public PartenaireDto modifier(
            @AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id,
            @Valid @RequestBody UpdatePartenaireRequest requete) {
        return partenaireService.modifier(appelant, id, requete);
    }

    @PostMapping("/{id}/suspendre")
    @PreAuthorize("hasAuthority('PERM_partenaire.gerer')")
    @Operation(summary = "Suspendre un partenaire (EF-PRT-05) : bloque immediatement ses acces API et plateforme")
    public PartenaireDto suspendre(@AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id) {
        return partenaireService.suspendre(appelant, id);
    }

    @PostMapping("/{id}/reactiver")
    @PreAuthorize("hasAuthority('PERM_partenaire.gerer')")
    @Operation(summary = "Reactiver un partenaire suspendu")
    public PartenaireDto reactiver(@AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id) {
        return partenaireService.reactiver(appelant, id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_partenaire.gerer')")
    @Operation(summary = "Supprimer un partenaire (EF-PRT-05) : suppression logique, donnees KYC conservees par la banque")
    public PartenaireDto supprimer(@AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id) {
        return partenaireService.supprimer(appelant, id);
    }
}
