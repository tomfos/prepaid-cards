package com.afriland.cartes.notification;

import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.notification.dto.EnvoyerNotificationManuelleRequest;
import com.afriland.cartes.notification.dto.NotificationDto;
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
@RequestMapping("/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Centre de notifications multicanal (EF-NOT)")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/moi")
    @Operation(summary = "Ma boite de reception (in-app) - tout profil authentifie")
    public PagedModel<NotificationDto> mesNotifications(
            @AuthenticationPrincipal AuthenticatedUser appelant,
            @PageableDefault(size = 20, sort = "horodatage") Pageable pageable) {
        return new PagedModel<>(notificationService.listerLesMiennes(appelant, pageable));
    }

    @PostMapping("/moi/{id}/marquer-lue")
    @Operation(summary = "Marquer une de mes notifications comme lue")
    public NotificationDto marquerLue(@AuthenticationPrincipal AuthenticatedUser appelant, @PathVariable UUID id) {
        return notificationService.marquerLue(appelant, id);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_notification.gerer')")
    @Operation(summary = "Superviser toutes les notifications envoyees (filtrable)")
    public PagedModel<NotificationDto> lister(
            @RequestParam(required = false) UUID destinataireId,
            @RequestParam(required = false) CanalNotification canal,
            @RequestParam(required = false) EvenementNotification evenement,
            @RequestParam(required = false) StatutEnvoiNotification statut,
            @PageableDefault(size = 20, sort = "horodatage") Pageable pageable) {
        return new PagedModel<>(notificationService.lister(destinataireId, canal, evenement, statut, pageable));
    }

    @PostMapping("/envoyer-manuel")
    @PreAuthorize("hasAuthority('PERM_notification.gerer')")
    @Operation(summary = "Envoyer une notification manuelle a un acteur (client, partenaire ou employe)")
    public ResponseEntity<NotificationDto> envoyerManuel(
            @AuthenticationPrincipal AuthenticatedUser appelant, @Valid @RequestBody EnvoyerNotificationManuelleRequest requete) {
        NotificationDto envoyee = notificationService.envoyerManuel(appelant, requete);
        return ResponseEntity.status(HttpStatus.CREATED).body(envoyee);
    }
}
