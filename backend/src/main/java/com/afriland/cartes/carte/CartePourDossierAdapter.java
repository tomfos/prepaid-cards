package com.afriland.cartes.carte;

import com.afriland.cartes.kyc.CartePourDossierPort;
import com.afriland.cartes.kyc.CarteResumePourDossier;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CartePourDossierAdapter implements CartePourDossierPort {

    private final CarteRepository carteRepository;

    @Override
    public Optional<CarteResumePourDossier> rechercherParDossier(UUID dossierId) {
        return carteRepository.findByDossier_Id(dossierId)
                .map(c -> new CarteResumePourDossier(c.getPanBloc1(), c.getPanBloc4()));
    }
}
