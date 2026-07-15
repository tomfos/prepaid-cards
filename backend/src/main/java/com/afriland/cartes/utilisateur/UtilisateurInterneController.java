package com.afriland.cartes.utilisateur;

import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.utilisateur.dto.ChangerRoleRequest;
import com.afriland.cartes.utilisateur.dto.CreateUtilisateurInterneRequest;
import com.afriland.cartes.utilisateur.dto.UtilisateurInterneCreeDto;
import com.afriland.cartes.utilisateur.dto.UtilisateurInterneDto;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/utilisateurs-internes")
@RequiredArgsConstructor
@Tag(name = "Utilisateurs internes", description = "Employes Afriland et gestion de leurs roles (EF-ADM-02)")
@PreAuthorize("hasAuthority('PERM_utilisateur.gerer')")
public class UtilisateurInterneController {

    private final UtilisateurInterneService utilisateurInterneService;

    @PostMapping
    @Operation(summary = "Creer un compte employe")
    public ResponseEntity<UtilisateurInterneCreeDto> creer(
            @AuthenticationPrincipal AuthenticatedUser appelant, @Valid @RequestBody CreateUtilisateurInterneRequest requete) {
        UtilisateurInterneCreeDto cree = utilisateurInterneService.creer(appelant, requete);
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    @GetMapping
    @Operation(summary = "Lister les employes (filtrable par role/statut, recherche libre, pagine)")
    public PagedModel<UtilisateurInterneDto> lister(
            @RequestParam(required = false) RoleUtilisateur role,
            @RequestParam(required = false) Boolean actif,
            @RequestParam(required = false) String recherche,
            @PageableDefault(size = 20, sort = "identifiantAd") Pageable pageable) {
        return new PagedModel<>(utilisateurInterneService.lister(role, actif, recherche, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detail d'un employe")
    public UtilisateurInterneDto obtenir(@PathVariable UUID id) {
        return utilisateurInterneService.obtenir(id);
    }

    @PatchMapping("/{id}/role")
    @Operation(summary = "Changer le role d'un employe")
    public UtilisateurInterneDto changerRole(
            @AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id, @Valid @RequestBody ChangerRoleRequest requete) {
        return utilisateurInterneService.changerRole(appelant, id, requete.role());
    }

    @PostMapping("/{id}/basculer-activation")
    @Operation(summary = "Activer/desactiver un compte employe")
    public UtilisateurInterneDto basculerActivation(@AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id) {
        return utilisateurInterneService.basculerActivation(appelant, id);
    }
}
