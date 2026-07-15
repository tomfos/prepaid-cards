package com.afriland.cartes.kyc;

import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.kyc.dto.DossierKycDto;
import com.afriland.cartes.kyc.dto.DossierKycPublicDto;
import com.afriland.cartes.kyc.dto.RejeterDossierRequest;
import com.afriland.cartes.kyc.dto.SoumettreDossierRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/dossiers-kyc")
@RequiredArgsConstructor
@Tag(name = "Dossiers KYC", description = "Souscription, suivi, consultation et rejet des dossiers KYC (EF-KYC)")
public class DossierKycController {

    private static final String AUTORISATION_LECTURE =
            "hasAnyAuthority('PERM_kyc.consulter_tout', 'PERM_kyc.consulter_partenaire')";

    private final DossierKycService dossierKycService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Souscription en ligne (EF-KYC-01/02) : identite du client + selfie/CNI recto/verso - endpoint public")
    public ResponseEntity<DossierKycDto> soumettre(
            @Valid @RequestPart("dossier") SoumettreDossierRequest requete,
            @RequestPart(value = "selfie", required = false) MultipartFile selfie,
            @RequestPart(value = "cniRecto", required = false) MultipartFile cniRecto,
            @RequestPart(value = "cniVerso", required = false) MultipartFile cniVerso) {
        DossierKycDto cree = dossierKycService.soumettre(requete, selfie, cniRecto, cniVerso);
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    @GetMapping("/reference/{reference}")
    @Operation(summary = "Suivi de dossier (EF-KYC-05) : statut minimal, sans authentification")
    public DossierKycPublicDto suivreParReference(@PathVariable String reference) {
        return dossierKycService.suivreParReference(reference);
    }

    @GetMapping
    @PreAuthorize(AUTORISATION_LECTURE)
    @Operation(summary = "Lister les dossiers KYC (EF-KYC-07) - un partenaire ne voit que les siens")
    public PagedModel<DossierKycDto> lister(
            @AuthenticationPrincipal AuthenticatedUser appelant,
            @RequestParam(required = false) UUID partenaireId,
            @RequestParam(required = false) StatutDossier statut,
            @RequestParam(required = false) String recherche,
            @PageableDefault(size = 20, sort = "dateSoumission") Pageable pageable) {
        return new PagedModel<>(dossierKycService.lister(appelant, partenaireId, statut, recherche, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize(AUTORISATION_LECTURE)
    @Operation(summary = "Detail d'un dossier KYC (avec documents et historique de statut)")
    public DossierKycDto obtenir(@AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id) {
        return dossierKycService.obtenir(appelant, id);
    }

    @GetMapping("/{id}/documents/{documentId}/fichier")
    @PreAuthorize(AUTORISATION_LECTURE)
    @Operation(summary = "Telecharger le fichier d'un document (selfie/CNI) pour verification")
    public ResponseEntity<byte[]> telechargerDocument(
            @AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id, @PathVariable UUID documentId) {
        byte[] contenu = dossierKycService.telechargerDocument(appelant, id, documentId);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(contenu);
    }

    @PostMapping("/{id}/rejeter")
    @PreAuthorize("hasAuthority('PERM_kyc.rejeter')")
    @Operation(summary = "Rejeter un dossier KYC : le client est notifie du motif")
    public DossierKycDto rejeter(
            @AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id,
            @Valid @RequestBody RejeterDossierRequest requete) {
        return dossierKycService.rejeter(appelant, id, requete.motif());
    }
}
