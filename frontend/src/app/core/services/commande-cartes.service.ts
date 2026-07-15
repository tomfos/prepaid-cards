import { Injectable, computed, inject } from "@angular/core";
import { Observable } from "rxjs";
import { tap } from "rxjs/operators";
import { MockDbService } from "./mock-db.service";
import { JournalAuditService } from "./journal-audit.service";
import { NotificationService } from "./notification.service";
import { CommandeCartes } from "../models";
import { genererId, isoMaintenant, simulerAppel } from "../utils";

/** Commandes de lots de cartes par les partenaires (EF-CRT-05). */
@Injectable({ providedIn: "root" })
export class CommandeCartesService {
  private readonly db = inject(MockDbService);
  private readonly audit = inject(JournalAuditService);
  private readonly notifications = inject(NotificationService);

  readonly commandes = this.db.commandes;

  parPartenaire(partenaireId: string) {
    return computed(() => this.commandes().filter((c) => c.partenaireId === partenaireId));
  }

  /** Stock restant = quantité commandée - quantité activée (EF-CRT-04). */
  stockRestant(partenaireId: string) {
    return computed(() => {
      const cmds = this.parPartenaire(partenaireId)();
      const commandees = cmds.reduce((s, c) => s + c.quantite, 0);
      const activees = cmds.reduce((s, c) => s + c.quantiteActivee, 0);
      return Math.max(0, commandees - activees);
    });
  }

  passerCommande(partenaireId: string, quantite: number): Observable<CommandeCartes> {
    const commande: CommandeCartes = {
      id: genererId(),
      partenaireId,
      quantite,
      dateCommande: isoMaintenant(),
      statut: "en_cours",
      quantiteVendue: 0,
      quantiteActivee: 0,
    };
    return simulerAppel(commande, 600).pipe(
      tap((c) => {
        this.db.setCommandes((arr) => [c, ...arr]);
        this.audit.enregistrer("Commande de lot de cartes", "COMMANDE_CARTES", `${quantite} cartes commandées.`, partenaireId);
        const partenaire = this.db.partenaires().find((p) => p.id === partenaireId);
        if (partenaire) this.notifications.envoyer("partenaire", partenaireId, partenaire.nom, "commande_traitee", "email", `Votre commande de ${quantite} cartes a été enregistrée et est en cours de traitement.`);
      }),
    );
  }
}
