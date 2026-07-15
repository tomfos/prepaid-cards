import { Injectable, inject } from "@angular/core";
import { Observable } from "rxjs";
import { tap } from "rxjs/operators";
import { MockDbService } from "./mock-db.service";
import { JournalAuditService } from "./journal-audit.service";
import { RoleInterne, UtilisateurInterne } from "../models";
import { genererId, isoMaintenant, simulerAppel } from "../utils";

/** Gestion des employés Afriland connectés via Active Directory (EF-ADM-02). */
@Injectable({ providedIn: "root" })
export class UtilisateurInterneService {
  private readonly db = inject(MockDbService);
  private readonly audit = inject(JournalAuditService);

  readonly utilisateurs = this.db.utilisateursInternes;

  creer(identifiantAD: string, nom: string, email: string, role: RoleInterne, agenceOuDirection: string): Observable<UtilisateurInterne> {
    const utilisateur: UtilisateurInterne = {
      id: genererId(),
      identifiantAD,
      nom,
      email,
      role,
      actif: true,
      agenceOuDirection,
      dateCreation: isoMaintenant(),
    };
    return simulerAppel(utilisateur, 500).pipe(
      tap((u) => {
        this.db.setUtilisateursInternes((arr) => [u, ...arr]);
        this.audit.enregistrer("Création d'utilisateur interne", "UTILISATEUR_INTERNE", `${u.identifiantAD} créé avec le rôle ${role}.`);
      }),
    );
  }

  changerRole(id: string, role: RoleInterne): Observable<void> {
    return simulerAppel(undefined, 350).pipe(
      tap(() => {
        this.db.setUtilisateursInternes((arr) => arr.map((u) => (u.id === id ? { ...u, role } : u)));
        this.audit.enregistrer("Modification de rôle", "UTILISATEUR_INTERNE", `Rôle changé en ${role}.`);
      }),
    );
  }

  basculerActivation(id: string): Observable<void> {
    return simulerAppel(undefined, 350).pipe(
      tap(() => {
        const u = this.utilisateurs().find((x) => x.id === id);
        this.db.setUtilisateursInternes((arr) => arr.map((x) => (x.id === id ? { ...x, actif: !x.actif } : x)));
        this.audit.enregistrer(u?.actif ? "Désactivation d'utilisateur" : "Réactivation d'utilisateur", "UTILISATEUR_INTERNE", `${u?.identifiantAD ?? id}`);
      }),
    );
  }
}
