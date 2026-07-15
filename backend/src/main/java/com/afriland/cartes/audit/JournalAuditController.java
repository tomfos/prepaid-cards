package com.afriland.cartes.audit;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * EF-ADM-03 / §12.3 : consultable par les profils habilites (lecture seule
 * audit/conformite, administrateurs) uniquement. Aucune mutation exposee -
 * l'immutabilite est deja imposee au niveau base (V1__init_schema.sql).
 */
@RestController
@RequestMapping("/journal-audit")
@RequiredArgsConstructor
@Tag(name = "Journal Audit", description = "Tracabilite infalsifiable des actions sensibles (EF-ADM-03, conservation 5 ans)")
@PreAuthorize("hasAuthority('PERM_audit.consulter')")
public class JournalAuditController {

    private final AuditService auditService;

    @GetMapping
    @Operation(summary = "Lister le journal d'audit (filtrable acteur/entite/partenaire/periode)")
    public PagedModel<JournalAuditDto> lister(
            @RequestParam(required = false) UUID acteurId,
            @RequestParam(required = false) String entiteConcernee,
            @RequestParam(required = false) UUID partenaireId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime debut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fin,
            @PageableDefault(size = 20, sort = "horodatage") Pageable pageable) {
        return new PagedModel<>(auditService.lister(acteurId, entiteConcernee, partenaireId, debut, fin, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detail d'une entree d'audit")
    public JournalAuditDto obtenir(@PathVariable UUID id) {
        return auditService.obtenir(id);
    }
}
