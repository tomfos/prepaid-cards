package com.afriland.cartes.notification;

import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.notification.dto.CreateGabaritRequest;
import com.afriland.cartes.notification.dto.GabaritDto;
import com.afriland.cartes.notification.dto.UpdateGabaritRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/gabarits-notification")
@RequiredArgsConstructor
@Tag(name = "Gabarits de notification", description = "Modeles de messages parametrables par evenement/canal (EF-NOT-04)")
@PreAuthorize("hasAuthority('PERM_notification.gerer')")
public class GabaritNotificationController {

    private final GabaritNotificationService gabaritNotificationService;

    @PostMapping
    @Operation(summary = "Creer un gabarit pour un evenement et un canal")
    public ResponseEntity<GabaritDto> creer(
            @AuthenticationPrincipal AuthenticatedUser appelant, @Valid @RequestBody CreateGabaritRequest requete) {
        GabaritDto cree = gabaritNotificationService.creer(appelant, requete);
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    @GetMapping
    @Operation(summary = "Lister tous les gabarits")
    public List<GabaritDto> lister() {
        return gabaritNotificationService.lister();
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Modifier un gabarit (sujet, corps, actif)")
    public GabaritDto modifier(
            @AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id, @RequestBody UpdateGabaritRequest requete) {
        return gabaritNotificationService.modifier(appelant, id, requete);
    }
}
