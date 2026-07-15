package com.afriland.cartes.realtime;

import com.afriland.cartes.transaction.dto.TransactionDto;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * EF-TRX-01 / EF-REP-03 / ENF-SCA-06 : diffusion temps reel des transactions
 * et signal de rafraichissement du tableau de bord, sans rechargement manuel.
 * Pas de broker de messages (hors perimetre) : bus d'evenements in-process -
 * suffisant pour un monolithe modulaire, cf. memoire backend-architecture.
 * Connexions SSE plutot que WebSocket natif : plus simple a tester (curl,
 * en-tete Authorization standard) et le CDC autorise explicitement les deux.
 */
@Slf4j
@Service
public class TempsReelService {

    private static final long PAS_DE_TIMEOUT = 0L;

    private final List<SseEmitter> transactionsBanque = new CopyOnWriteArrayList<>();
    private final Map<UUID, List<SseEmitter>> transactionsParPartenaire = new ConcurrentHashMap<>();
    private final List<SseEmitter> tableauDeBordBanque = new CopyOnWriteArrayList<>();
    private final Map<UUID, List<SseEmitter>> tableauDeBordParPartenaire = new ConcurrentHashMap<>();

    public SseEmitter abonnerTransactionsBanque() {
        return creerEtEnregistrer(transactionsBanque);
    }

    public SseEmitter abonnerTransactionsPartenaire(UUID partenaireId) {
        return creerEtEnregistrer(transactionsParPartenaire.computeIfAbsent(partenaireId, id -> new CopyOnWriteArrayList<>()));
    }

    public SseEmitter abonnerTableauDeBordBanque() {
        return creerEtEnregistrer(tableauDeBordBanque);
    }

    public SseEmitter abonnerTableauDeBordPartenaire(UUID partenaireId) {
        return creerEtEnregistrer(tableauDeBordParPartenaire.computeIfAbsent(partenaireId, id -> new CopyOnWriteArrayList<>()));
    }

    /** Appelee par TransactionService a chaque transaction enregistree (EF-TRX-01). */
    public void notifierNouvelleTransaction(TransactionDto transaction) {
        envoyerA(transactionsBanque, "transaction", transaction);
        envoyerA(transactionsParPartenaire.get(transaction.partenaireId()), "transaction", transaction);
        // Toute nouvelle transaction impacte les KPI du tableau de bord (EF-REP-03) : signal leger,
        // au frontend de rappeler GET /dashboard plutot que de re-emettre tout le payload agrege ici.
        envoyerA(tableauDeBordBanque, "rafraichir", "transaction");
        envoyerA(tableauDeBordParPartenaire.get(transaction.partenaireId()), "rafraichir", "transaction");
    }

    /** Maintient les connexions ouvertes a travers les proxies/load-balancers (ENF-SCA-06) et purge les mortes. */
    @Scheduled(fixedRate = 30_000)
    public void envoyerBattementCoeur() {
        Instant maintenant = Instant.now();
        envoyerA(transactionsBanque, "battement", maintenant);
        transactionsParPartenaire.values().forEach(liste -> envoyerA(liste, "battement", maintenant));
        envoyerA(tableauDeBordBanque, "battement", maintenant);
        tableauDeBordParPartenaire.values().forEach(liste -> envoyerA(liste, "battement", maintenant));
    }

    private SseEmitter creerEtEnregistrer(List<SseEmitter> registre) {
        SseEmitter emetteur = new SseEmitter(PAS_DE_TIMEOUT);
        registre.add(emetteur);
        Runnable nettoyage = () -> registre.remove(emetteur);
        emetteur.onCompletion(nettoyage);
        emetteur.onTimeout(nettoyage);
        emetteur.onError(e -> nettoyage.run());
        return emetteur;
    }

    private void envoyerA(List<SseEmitter> emetteurs, String nomEvenement, Object donnee) {
        if (emetteurs == null || emetteurs.isEmpty()) {
            return;
        }
        List<SseEmitter> morts = new ArrayList<>();
        for (SseEmitter emetteur : emetteurs) {
            try {
                emetteur.send(SseEmitter.event().name(nomEvenement).data(donnee));
            } catch (IOException | IllegalStateException e) {
                morts.add(emetteur);
            }
        }
        emetteurs.removeAll(morts);
    }
}
