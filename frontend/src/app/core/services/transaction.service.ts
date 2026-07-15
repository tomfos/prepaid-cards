import { Injectable, computed, inject } from "@angular/core";
import { interval } from "rxjs";
import { MockDbService } from "./mock-db.service";
import { MoyenPaiement, StatutTransaction, Transaction } from "../models";
import { genererId, creerUtilsAleatoires } from "../utils";

export interface FiltreTransactions {
  partenaireId?: string;
  statut?: StatutTransaction;
  moyen?: MoyenPaiement;
  depuis?: Date;
  recherche?: string;
}

/**
 * Suivi temps réel des transactions (EF-TRX). En production, ce flux vient
 * d'un WebSocket/SSE (ENF-SCA-06) alimenté par le bus d'événements de la
 * gateway. En attendant le backend, un minuteur local injecte de nouvelles
 * transactions simulées dans le store réactif — les composants qui lisent
 * `transactions()` (un signal) se mettent à jour sans rechargement, exactement
 * comme ils le feraient avec un vrai flux poussé par le serveur.
 */
@Injectable({ providedIn: "root" })
export class TransactionService {
  private readonly db = inject(MockDbService);
  private readonly rnd = creerUtilsAleatoires(Date.now() % 100000);
  private simulationDemarree = false;

  readonly transactions = this.db.transactions;

  filtrer(filtre: FiltreTransactions) {
    return computed(() => {
      let liste = this.transactions();
      if (filtre.partenaireId) liste = liste.filter((t) => t.partenaireId === filtre.partenaireId);
      if (filtre.statut) liste = liste.filter((t) => t.statut === filtre.statut);
      if (filtre.moyen) liste = liste.filter((t) => t.moyen === filtre.moyen);
      if (filtre.depuis) liste = liste.filter((t) => new Date(t.horodatage) >= filtre.depuis!);
      if (filtre.recherche) {
        const q = filtre.recherche.toLowerCase();
        liste = liste.filter((t) => t.reference.toLowerCase().includes(q) || t.payeur?.toLowerCase().includes(q));
      }
      return liste;
    });
  }

  enregistrer(partenaireId: string, dossierId: string | undefined, payeur: string | undefined, montant: number, moyen: MoyenPaiement, statut: StatutTransaction): void {
    const transaction: Transaction = {
      id: genererId(),
      reference: `TRX-${crypto.randomUUID().slice(0, 6).toUpperCase()}`,
      partenaireId,
      dossierId,
      payeur,
      montant,
      devise: "XAF",
      moyen,
      statut,
      horodatage: new Date().toISOString(),
    };
    this.db.setTransactions((arr) => [transaction, ...arr]);
  }

  /** Démarre l'injection périodique de transactions de démonstration (dynamisme EF-REP-03). */
  demarrerSimulationTempsReel(): void {
    if (this.simulationDemarree) return;
    this.simulationDemarree = true;

    interval(9000).subscribe(() => {
      const partenaires = this.db.partenaires().filter((p) => p.statut === "actif");
      if (partenaires.length === 0) return;
      const partenaire = this.rnd.parmi(partenaires);
      const statut: StatutTransaction = (["succes", "succes", "succes", "en_attente", "echec"] as const)[this.rnd.entier(0, 4)];
      const moyen: MoyenPaiement = this.rnd.parmi(["OM", "MoMo", "SARA"]);
      const montant = this.rnd.parmi([5000, 7500, 10000, 15000, 20000, 25000]);
      this.enregistrer(partenaire.id, undefined, undefined, montant, moyen, statut);
    });
  }
}
