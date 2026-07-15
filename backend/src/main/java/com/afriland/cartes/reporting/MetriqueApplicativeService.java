package com.afriland.cartes.reporting;

import com.afriland.cartes.reporting.dto.TableauDeBordDto.MetriqueServiceDto;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * EF-GTW-06 / ENF-SCA-02 : identification du "service" (ici, endpoint) le
 * plus sollicite. Contrairement au frontend (donnees simulees, faute de vraie
 * supervision), on exploite ici les metriques REELLES deja collectees par
 * Spring Boot Actuator/Micrometer (timer {@code http.server.requests},
 * instrumente automatiquement pour chaque requete) - aucune donnee inventee.
 */
@Service
@RequiredArgsConstructor
public class MetriqueApplicativeService {

    private final MeterRegistry meterRegistry;

    public List<MetriqueServiceDto> metriquesParEndpoint() {
        Map<String, List<Timer>> parUri = meterRegistry.find("http.server.requests").timers().stream()
                .filter(t -> t.getId().getTag("uri") != null)
                .collect(Collectors.groupingBy(t -> t.getId().getTag("uri")));

        return parUri.entrySet().stream()
                .map(entree -> construireMetrique(entree.getKey(), entree.getValue()))
                .sorted(Comparator.comparingLong(MetriqueServiceDto::appelsTotal).reversed())
                .toList();
    }

    private MetriqueServiceDto construireMetrique(String uri, List<Timer> mesures) {
        long appels = mesures.stream().mapToLong(Timer::count).sum();
        double tempsTotalMs = mesures.stream().mapToDouble(t -> t.totalTime(TimeUnit.MILLISECONDS)).sum();
        double tempsMoyenMs = appels == 0 ? 0 : tempsTotalMs / appels;
        long erreurs = mesures.stream()
                .filter(t -> estStatutErreur(t.getId().getTag("status")))
                .mapToLong(Timer::count)
                .sum();
        double tauxErreurPct = appels == 0 ? 0 : Math.round(erreurs * 1000.0 / appels) / 10.0;
        return new MetriqueServiceDto(uri, appels, Math.round(tempsMoyenMs * 10) / 10.0, tauxErreurPct);
    }

    private boolean estStatutErreur(String statut) {
        return statut != null && (statut.startsWith("4") || statut.startsWith("5"));
    }
}
