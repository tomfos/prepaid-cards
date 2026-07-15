import { Injectable, computed, inject } from "@angular/core";
import { Observable } from "rxjs";
import { tap } from "rxjs/operators";
import { MockDbService } from "./mock-db.service";
import { JournalAuditService } from "./journal-audit.service";
import { CredentialApi } from "../models";
import { genererId, isoMaintenant, simulerAppel } from "../utils";

const DUREE_VALIDITE_TOKEN_JOURS = 365;

/** Cycle de vie des identifiants API par partenaire (EF-TOK). */
@Injectable({ providedIn: "root" })
export class CredentialApiService {
  private readonly db = inject(MockDbService);
  private readonly audit = inject(JournalAuditService);

  readonly credentials = this.db.credentials;

  parPartenaire(partenaireId: string) {
    return computed(() => this.credentials().filter((c) => c.partenaireId === partenaireId));
  }

  genererPour(partenaireId: string): Observable<CredentialApi> {
    const partenaire = this.db.partenaires().find((p) => p.id === partenaireId);
    const credential: CredentialApi = {
      id: genererId(),
      partenaireId,
      appId: `${partenaire?.codePartenaire ?? "PARTNER"}_${crypto.randomUUID().slice(0, 4).toUpperCase()}`,
      secretApercu: `sk_live_••••••••${crypto.randomUUID().slice(0, 4)}`,
      tokenApercu: `tok_••••••••${crypto.randomUUID().slice(0, 4)}`,
      dateEmission: isoMaintenant(),
      dateExpiration: new Date(Date.now() + DUREE_VALIDITE_TOKEN_JOURS * 86_400_000).toISOString(),
      statut: "actif",
      environnement: "production",
    };
    return simulerAppel(credential, 500).pipe(
      tap((c) => {
        this.db.setCredentials((arr) => [c, ...arr]);
        this.audit.enregistrer("Génération de token API", "CREDENTIAL_API", `Nouvel App ID ${c.appId} généré.`, partenaireId);
      }),
    );
  }

  faireRotation(credentialId: string): Observable<CredentialApi> {
    const ancien = this.credentials().find((c) => c.id === credentialId);
    if (!ancien) throw new Error("Identifiant introuvable.");
    const nouveau: CredentialApi = {
      ...ancien,
      id: genererId(),
      secretApercu: `sk_live_••••••••${crypto.randomUUID().slice(0, 4)}`,
      tokenApercu: `tok_••••••••${crypto.randomUUID().slice(0, 4)}`,
      dateEmission: isoMaintenant(),
      dateExpiration: new Date(Date.now() + DUREE_VALIDITE_TOKEN_JOURS * 86_400_000).toISOString(),
      statut: "actif",
      derniereUtilisation: undefined,
    };
    return simulerAppel(nouveau, 500).pipe(
      tap((c) => {
        this.db.setCredentials((arr) => [c, ...arr.map((x) => (x.id === credentialId ? { ...x, statut: "expire" as const } : x))]);
        this.audit.enregistrer("Rotation de token API", "CREDENTIAL_API", `Token ${ancien.appId} remplacé (période de recouvrement active).`, ancien.partenaireId);
      }),
    );
  }

  revoquer(credentialId: string): Observable<void> {
    const cred = this.credentials().find((c) => c.id === credentialId);
    return simulerAppel(undefined, 400).pipe(
      tap(() => {
        this.db.setCredentials((arr) =>
          arr.map((c) => (c.id === credentialId ? { ...c, statut: "revoque", dateRevocation: isoMaintenant() } : c)),
        );
        if (cred) this.audit.enregistrer("Révocation de token API", "CREDENTIAL_API", `Token ${cred.appId} révoqué immédiatement.`, cred.partenaireId);
      }),
    );
  }

  revoquerToutPour(partenaireId: string): void {
    this.db.setCredentials((arr) =>
      arr.map((c) => (c.partenaireId === partenaireId && c.statut === "actif" ? { ...c, statut: "revoque", dateRevocation: isoMaintenant() } : c)),
    );
  }
}
