package com.afriland.cartes.carte;

import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.carte.dto.CommandeCartesDto;
import com.afriland.cartes.carte.dto.CreateCommandeRequest;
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
@RequestMapping("/commandes-cartes")
@RequiredArgsConstructor
@Tag(name = "Commandes de cartes", description = "Lots de cartes commandes par un partenaire (EF-CRT-04/05)")
@PreAuthorize("hasAnyAuthority('PERM_commande.passer', 'PERM_partenaire.gerer', 'PERM_partenaire.consulter_activite')")
public class CommandeCartesController {

    private final CommandeCartesService commandeCartesService;

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_commande.passer')")
    @Operation(summary = "Passer une commande de cartes pour son propre partenaire")
    public ResponseEntity<CommandeCartesDto> creer(
            @AuthenticationPrincipal AuthenticatedUser appelant, @Valid @RequestBody CreateCommandeRequest requete) {
        CommandeCartesDto creee = commandeCartesService.creer(appelant, requete);
        return ResponseEntity.status(HttpStatus.CREATED).body(creee);
    }

    @GetMapping
    @Operation(summary = "Lister les commandes (avec quantites vendues/activees calculees) - un partenaire ne voit que les siennes")
    public PagedModel<CommandeCartesDto> lister(
            @AuthenticationPrincipal AuthenticatedUser appelant,
            @RequestParam(required = false) UUID partenaireId,
            @RequestParam(required = false) StatutCommande statut,
            @PageableDefault(size = 20, sort = "dateCommande") Pageable pageable) {
        return new PagedModel<>(commandeCartesService.lister(appelant, partenaireId, statut, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detail d'une commande de cartes")
    public CommandeCartesDto obtenir(@AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id) {
        return commandeCartesService.obtenir(appelant, id);
    }

    @PostMapping("/{id}/livrer")
    @PreAuthorize("hasAuthority('PERM_partenaire.gerer')")
    @Operation(summary = "Marquer une commande comme livree (le partenaire recoit alors son stock)")
    public CommandeCartesDto livrer(@AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id) {
        return commandeCartesService.livrer(appelant, id);
    }

    @PostMapping("/{id}/annuler")
    @PreAuthorize("hasAnyAuthority('PERM_commande.passer', 'PERM_partenaire.gerer')")
    @Operation(summary = "Annuler une commande encore en cours")
    public CommandeCartesDto annuler(@AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id) {
        return commandeCartesService.annuler(appelant, id);
    }
}
