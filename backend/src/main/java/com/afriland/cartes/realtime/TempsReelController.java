package com.afriland.cartes.realtime;

import com.afriland.cartes.auth.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * EF-TRX-01 / EF-REP-03 / ENF-SCA-06 : flux SSE. Un partenaire ne recoit que
 * ses propres transactions (cloisonnement applique cote serveur, jamais
 * confie au client) ; la banque recoit le flux global.
 */
@RestController
@RequestMapping("/temps-reel")
@RequiredArgsConstructor
@Tag(name = "Temps reel", description = "Diffusion SSE des transactions et rafraichissement du tableau de bord")
public class TempsReelController {

    private final TempsReelService tempsReelService;

    @GetMapping(value = "/transactions", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasAnyAuthority('PERM_transaction.consulter_tout', 'PERM_transaction.consulter_partenaire')")
    @Operation(summary = "Flux SSE des nouvelles transactions, sans rechargement manuel (EF-TRX-01)")
    public SseEmitter transactions(@AuthenticationPrincipal AuthenticatedUser appelant) {
        return appelant.estUnPartenaire()
                ? tempsReelService.abonnerTransactionsPartenaire(appelant.partenaireId())
                : tempsReelService.abonnerTransactionsBanque();
    }

    @GetMapping(value = "/tableau-de-bord", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasAnyAuthority('PERM_kyc.consulter_tout', 'PERM_kyc.consulter_partenaire', "
            + "'PERM_transaction.consulter_tout', 'PERM_transaction.consulter_partenaire', "
            + "'PERM_partenaire.consulter_activite', 'PERM_partenaire.gerer')")
    @Operation(summary = "Signal de rafraichissement du tableau de bord a chaque evenement impactant les KPI (EF-REP-03)")
    public SseEmitter tableauDeBord(@AuthenticationPrincipal AuthenticatedUser appelant) {
        return appelant.estUnPartenaire()
                ? tempsReelService.abonnerTableauDeBordPartenaire(appelant.partenaireId())
                : tempsReelService.abonnerTableauDeBordBanque();
    }
}
