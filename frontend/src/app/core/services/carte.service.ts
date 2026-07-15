import { Injectable, computed, inject } from "@angular/core";
import { MockDbService } from "./mock-db.service";

/**
 * Lecture des cartes prépayées (EF-CRT). L'activation d'une carte a lieu dans
 * AgentPortal, hors du périmètre de cette plateforme (§7.1 du cahier des
 * charges) : ce service n'expose donc que la consultation des données de
 * carte déjà activées (rapatriées depuis AgentPortal), jamais leur création.
 */
@Injectable({ providedIn: "root" })
export class CarteService {
  private readonly db = inject(MockDbService);

  readonly cartes = this.db.cartes;

  parDossier(dossierId: string) {
    return computed(() => this.cartes().find((c) => c.dossierId === dossierId));
  }
}
