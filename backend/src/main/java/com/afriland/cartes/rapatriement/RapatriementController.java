package com.afriland.cartes.rapatriement;

import com.afriland.cartes.audit.AuditService;
import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.rapatriement.dto.EtatRapatriementDto;
import com.afriland.cartes.rapatriement.dto.RapatriementResultatDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * EF-ADM ("superviser le rapatriement") : reserve a l'administrateur banque.
 * Le declenchement AUTOMATIQUE (tache planifiee) n'a pas d'auteur humain et
 * n'est donc pas journalise dans le journal d'audit (reserve aux actions
 * humaines, EF-ADM-03) - seul le declenchement manuel ci-dessous l'est.
 */
@RestController
@RequestMapping("/rapatriement")
@RequiredArgsConstructor
@Tag(name = "Rapatriement NAS", description = "Rapatriement planifie MinIO -> NAS avec verification d'integrite (EF-DOC-03/05/07)")
public class RapatriementController {

    private final RapatriementService rapatriementService;
    private final AuditService auditService;

    @PostMapping("/lancer")
    @PreAuthorize("hasAuthority('PERM_parametre.gerer')")
    @Operation(summary = "Declencher manuellement le rapatriement (normalement execute automatiquement selon la frequence configuree)")
    public RapatriementResultatDto lancer(@AuthenticationPrincipal AuthenticatedUser appelant) {
        RapatriementResultatDto resultat = rapatriementService.executer();
        auditService.enregistrer(appelant, "Déclenchement manuel du rapatriement NAS", "DOCUMENT", null,
                Map.of("traites", resultat.traites(), "echecs", resultat.echecs()));
        return resultat;
    }

    @GetMapping("/etat")
    @PreAuthorize("hasAnyAuthority('PERM_parametre.gerer', 'PERM_audit.consulter')")
    @Operation(summary = "Etat global du rapatriement (documents en attente/rapatries/en echec)")
    public EtatRapatriementDto etat() {
        return rapatriementService.etat();
    }
}
