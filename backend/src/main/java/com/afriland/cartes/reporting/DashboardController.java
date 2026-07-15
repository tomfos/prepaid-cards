package com.afriland.cartes.reporting;

import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.reporting.dto.TableauDeBordDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * EF-REP : tableau de bord decisionnel temps reel. Une meme forme de reponse
 * sert la vue banque (globale) et la vue partenaire (cloisonnee sur ses
 * propres donnees) - cf. {@link DashboardService}.
 */
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Tag(name = "Tableau de bord", description = "Agregations decisionnelles temps reel (EF-REP-01/03/05)")
@PreAuthorize("hasAnyAuthority('PERM_kyc.consulter_tout', 'PERM_kyc.consulter_partenaire', "
        + "'PERM_transaction.consulter_tout', 'PERM_transaction.consulter_partenaire', "
        + "'PERM_partenaire.consulter_activite', 'PERM_partenaire.gerer')")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    @Operation(summary = "Tableau de bord (ventes, KYC, transactions, top partenaires, service le plus sollicite...)")
    public TableauDeBordDto obtenir(@AuthenticationPrincipal AuthenticatedUser appelant) {
        return dashboardService.obtenir(appelant);
    }
}
