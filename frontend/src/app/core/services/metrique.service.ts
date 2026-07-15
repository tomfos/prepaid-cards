import { Injectable, computed, signal } from "@angular/core";
import { interval } from "rxjs";
import { MetriqueService as MetriqueServiceModel } from "../models";
import { creerUtilsAleatoires } from "../utils";

const rnd = creerUtilsAleatoires(77);

/** Charge de référence par service — hypothèse a priori du cahier des charges (ENF-SCA-02). */
const BASE: MetriqueServiceModel[] = [
  { service: "Service KYC (souscription + upload MinIO)", appelsParMinute: 1840, tempsReponseMoyenMs: 310, tauxErreurPct: 0.4, volumeDonneesMoParHeure: 940 },
  { service: "Gateway API", appelsParMinute: 2120, tempsReponseMoyenMs: 90, tauxErreurPct: 0.2, volumeDonneesMoParHeure: 610 },
  { service: "Service Transactions", appelsParMinute: 960, tempsReponseMoyenMs: 140, tauxErreurPct: 0.6, volumeDonneesMoParHeure: 210 },
  { service: "Service Paiement", appelsParMinute: 780, tempsReponseMoyenMs: 260, tauxErreurPct: 1.1, volumeDonneesMoParHeure: 95 },
  { service: "Service Cartes / Activation", appelsParMinute: 340, tempsReponseMoyenMs: 180, tauxErreurPct: 0.3, volumeDonneesMoParHeure: 40 },
  { service: "Service Notifications", appelsParMinute: 610, tempsReponseMoyenMs: 60, tauxErreurPct: 0.8, volumeDonneesMoParHeure: 30 },
  { service: "Service Rapatriement NAS", appelsParMinute: 95, tempsReponseMoyenMs: 420, tauxErreurPct: 1.4, volumeDonneesMoParHeure: 780 },
  { service: "Service Exports", appelsParMinute: 60, tempsReponseMoyenMs: 510, tauxErreurPct: 0.5, volumeDonneesMoParHeure: 120 },
];

/**
 * Métriques par service (EF-GTW-06, ENF-SCA-02) — permettent d'identifier le
 * service le plus sollicité pour prioriser dimensionnement et tests de charge.
 * En production ces valeurs viennent de la supervision (Prometheus/Grafana ou
 * équivalent) ; ici un léger bruit périodique simule un système vivant.
 */
@Injectable({ providedIn: "root" })
export class MetriqueService {
  private readonly _metriques = signal<MetriqueServiceModel[]>(structuredClone(BASE));
  readonly metriques = this._metriques.asReadonly();

  readonly serviceLePlusSollicite = computed(() =>
    [...this.metriques()].sort((a, b) => b.appelsParMinute - a.appelsParMinute)[0],
  );

  constructor() {
    interval(6000).subscribe(() => {
      this._metriques.update((liste) =>
        liste.map((m) => ({
          ...m,
          appelsParMinute: Math.max(10, Math.round(m.appelsParMinute * (0.94 + rnd.valeur() * 0.12))),
          tempsReponseMoyenMs: Math.max(20, Math.round(m.tempsReponseMoyenMs * (0.9 + rnd.valeur() * 0.2))),
        })),
      );
    });
  }
}
