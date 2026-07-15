package com.afriland.cartes.transaction;

import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.transaction.dto.CreateTransactionRequest;
import com.afriland.cartes.transaction.dto.TransactionDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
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

/**
 * EF-TRX : suivi des transactions. Pas de permission dediee "creer une
 * transaction" dans le catalogue du frontend (elles proviennent en principe
 * d'un systeme de paiement externe / de la gateway, pas d'une action humaine
 * dans l'UI) - la lecture et l'ecriture partagent donc ici la meme
 * autorisation ; a affiner si un jour une permission specifique est ajoutee.
 */
@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Suivi des flux rattaches aux dossiers KYC (EF-TRX) - module Paiement volontairement absent")
@PreAuthorize("hasAnyAuthority('PERM_transaction.consulter_tout', 'PERM_transaction.consulter_partenaire')")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    @Operation(summary = "Enregistrer une transaction rattachee a un dossier KYC")
    public ResponseEntity<TransactionDto> creer(
            @AuthenticationPrincipal AuthenticatedUser appelant, @Valid @RequestBody CreateTransactionRequest requete) {
        TransactionDto creee = transactionService.creer(appelant, requete);
        return ResponseEntity.status(HttpStatus.CREATED).body(creee);
    }

    @GetMapping
    @Operation(summary = "Lister les transactions (EF-TRX-02) - filtrable partenaire/statut/moyen/periode, pagine")
    public PagedModel<TransactionDto> lister(
            @AuthenticationPrincipal AuthenticatedUser appelant,
            @RequestParam(required = false) UUID partenaireId,
            @RequestParam(required = false) StatutTransaction statut,
            @RequestParam(required = false) MoyenPaiement moyen,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime debut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fin,
            @PageableDefault(size = 20, sort = "horodatage") Pageable pageable) {
        return new PagedModel<>(transactionService.lister(appelant, partenaireId, statut, moyen, debut, fin, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detail d'une transaction (EF-TRX-04)")
    public TransactionDto obtenir(@AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id) {
        return transactionService.obtenir(appelant, id);
    }
}
