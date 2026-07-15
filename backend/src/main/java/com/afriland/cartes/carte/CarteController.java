package com.afriland.cartes.carte;

import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.carte.dto.ActiverCarteRequest;
import com.afriland.cartes.carte.dto.CarteDto;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cartes")
@RequiredArgsConstructor
@Tag(name = "Cartes", description = "Activation et gestion des cartes prepayees (EF-CRT) - regle PAN critique")
@PreAuthorize("hasAnyAuthority('PERM_carte.activer', 'PERM_carte.bloquer', 'PERM_commande.passer', "
        + "'PERM_partenaire.gerer', 'PERM_partenaire.consulter_activite', 'PERM_kyc.consulter_partenaire')")
public class CarteController {

    private final CarteService carteService;

    @PostMapping("/activer")
    @PreAuthorize("hasAuthority('PERM_carte.activer')")
    @Operation(summary = "Activer une carte (EF-CRT-01/02) : genere le PAN (blocs 1 et 4 uniquement)")
    public ResponseEntity<CarteDto> activer(
            @AuthenticationPrincipal AuthenticatedUser appelant, @Valid @RequestBody ActiverCarteRequest requete) {
        CarteDto activee = carteService.activer(appelant, requete);
        return ResponseEntity.status(HttpStatus.CREATED).body(activee);
    }

    @PostMapping("/{id}/bloquer")
    @PreAuthorize("hasAuthority('PERM_carte.bloquer')")
    @Operation(summary = "Bloquer une carte activee (perte, vol, fraude suspectee)")
    public CarteDto bloquer(@AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id) {
        return carteService.bloquer(appelant, id);
    }

    @GetMapping
    @Operation(summary = "Lister les cartes (filtrable par commande/statut) - un partenaire ne voit que les siennes")
    public PagedModel<CarteDto> lister(
            @AuthenticationPrincipal AuthenticatedUser appelant,
            @RequestParam(required = false) UUID partenaireId,
            @RequestParam(required = false) UUID commandeId,
            @RequestParam(required = false) StatutCarte statut,
            @PageableDefault(size = 20) Pageable pageable) {
        return new PagedModel<>(carteService.lister(appelant, partenaireId, commandeId, statut, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detail d'une carte (PAN toujours affiche masque cote frontend)")
    public CarteDto obtenir(@AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id) {
        return carteService.obtenir(appelant, id);
    }

    @GetMapping("/dossier/{dossierId}")
    @Operation(summary = "Carte associee a un dossier KYC (le cas echeant)")
    public CarteDto obtenirParDossier(@AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID dossierId) {
        return carteService.obtenirParDossier(appelant, dossierId);
    }
}
