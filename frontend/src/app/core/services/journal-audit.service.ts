import { Injectable, computed, inject } from "@angular/core";
import { JournalAudit } from "../models";
import { MockDbService } from "./mock-db.service";
import { AuthService } from "./auth.service";
import { genererId, isoMaintenant } from "../utils";

/**
 * Traçabilité infalsifiable (EF-ADM-03, §12.3). Toute action sensible du
 * frontend appelle `enregistrer()` — côté backend réel, cette écriture serait
 * en base append-only, hors de portée applicative de modification.
 */
@Injectable({ providedIn: "root" })
export class JournalAuditService {
  private readonly db = inject(MockDbService);
  private readonly auth = inject(AuthService);

  readonly entrees = computed(() =>
    [...this.db.journalAudit()].sort(
      (a, b) => new Date(b.horodatage).getTime() - new Date(a.horodatage).getTime(),
    ),
  );

  enregistrer(action: string, entiteConcernee: string, detail: string, partenaireId?: string): void {
    const session = this.auth.session();
    const entree: JournalAudit = {
      id: genererId(),
      acteurId: session?.acteurId ?? "anonyme",
      acteurNom: session?.emailOuIdentifiant ?? "Anonyme",
      acteurRole: session?.role ?? session?.profil ?? "inconnu",
      action,
      entiteConcernee,
      horodatage: isoMaintenant(),
      detail,
      partenaireId,
    };
    this.db.setJournalAudit((arr) => [entree, ...arr]);
  }

  parPartenaire(partenaireId: string) {
    return computed(() => this.entrees().filter((e) => e.partenaireId === partenaireId));
  }
}
