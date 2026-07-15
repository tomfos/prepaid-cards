package com.afriland.cartes.notification;

import com.afriland.cartes.audit.AuditService;
import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.common.exception.RessourceIntrouvableException;
import com.afriland.cartes.notification.dto.CreateGabaritRequest;
import com.afriland.cartes.notification.dto.GabaritDto;
import com.afriland.cartes.notification.dto.UpdateGabaritRequest;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** EF-NOT-04 : gabarits parametrables par evenement et par canal, sans intervention technique. */
@Service
@RequiredArgsConstructor
public class GabaritNotificationService {

    private static final String ENTITE = "GABARIT_NOTIFICATION";

    private final GabaritNotificationRepository gabaritRepository;
    private final AuditService auditService;

    @Transactional
    public GabaritDto creer(AuthenticatedUser appelant, CreateGabaritRequest requete) {
        GabaritNotification gabarit = new GabaritNotification();
        gabarit.setEvenement(requete.evenement());
        gabarit.setCanal(requete.canal());
        gabarit.setSujet(requete.sujet());
        gabarit.setCorps(requete.corps());
        gabarit.setActif(true);
        gabaritRepository.save(gabarit);
        auditService.enregistrer(appelant, "Création de gabarit de notification", ENTITE, null,
                Map.of("evenement", requete.evenement().name(), "canal", requete.canal().name()));
        return GabaritDto.depuis(gabarit);
    }

    @Transactional(readOnly = true)
    public List<GabaritDto> lister() {
        return gabaritRepository.findAll().stream().map(GabaritDto::depuis).toList();
    }

    @Transactional
    public GabaritDto modifier(AuthenticatedUser appelant, UUID id, UpdateGabaritRequest requete) {
        GabaritNotification gabarit = trouverOuLever(id);
        if (requete.sujet() != null) {
            gabarit.setSujet(requete.sujet());
        }
        if (requete.corps() != null && !requete.corps().isBlank()) {
            gabarit.setCorps(requete.corps());
        }
        if (requete.actif() != null) {
            gabarit.setActif(requete.actif());
        }
        auditService.enregistrer(appelant, "Modification de gabarit de notification", ENTITE, null,
                Map.of("evenement", gabarit.getEvenement().name(), "canal", gabarit.getCanal().name()));
        return GabaritDto.depuis(gabarit);
    }

    private GabaritNotification trouverOuLever(UUID id) {
        return gabaritRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Gabarit introuvable : " + id));
    }
}
