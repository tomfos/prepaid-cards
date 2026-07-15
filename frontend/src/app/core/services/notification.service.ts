import { Injectable, computed, inject } from "@angular/core";
import { Observable } from "rxjs";
import { tap } from "rxjs/operators";
import { MockDbService } from "./mock-db.service";
import { JournalAuditService } from "./journal-audit.service";
import {
  CanalNotification,
  DestinataireType,
  EvenementNotification,
  GabaritNotification,
  Notification,
} from "../models";
import { genererId, isoMaintenant, simulerAppel } from "../utils";

/** Centre de notifications multicanal (EF-NOT). Envoi asynchrone simulé. */
@Injectable({ providedIn: "root" })
export class NotificationService {
  private readonly db = inject(MockDbService);
  private readonly audit = inject(JournalAuditService);

  readonly notifications = this.db.notifications;
  readonly gabarits = this.db.gabarits;

  readonly nonLues = computed(() => this.notifications().filter((n) => !n.lu).length);

  pourDestinataire(destinataireId: string) {
    return computed(() => this.notifications().filter((n) => n.destinataireId === destinataireId));
  }

  envoyer(
    destinataireType: DestinataireType,
    destinataireId: string,
    destinataireNom: string,
    evenement: EvenementNotification,
    canal: CanalNotification,
    message: string,
  ): void {
    const notification: Notification = {
      id: genererId(),
      destinataireId,
      destinataireType,
      destinataireNom,
      canal,
      evenement,
      message,
      statutEnvoi: "envoyee",
      horodatage: isoMaintenant(),
      lu: false,
    };
    // EF-NOT-06 : l'envoi ne doit pas ralentir le parcours utilisateur — file simulée en asynchrone immédiat.
    queueMicrotask(() => this.db.setNotifications((arr) => [notification, ...arr]));
  }

  /** Envoi manuel par un utilisateur habilité (ex. admin/gestionnaire depuis la fiche d'un partenaire) — EF-NOT-01. */
  envoyerManuelle(destinataireType: DestinataireType, destinataireId: string, destinataireNom: string, message: string, canal: CanalNotification): Observable<void> {
    return simulerAppel(undefined, 400).pipe(
      tap(() => {
        this.envoyer(destinataireType, destinataireId, destinataireNom, "message_manuel", canal, message);
        this.audit.enregistrer("Envoi de notification manuelle", "NOTIFICATION", `Message envoyé à ${destinataireNom} via ${canal}.`);
      }),
    );
  }

  marquerLue(id: string): void {
    this.db.setNotifications((arr) => arr.map((n) => (n.id === id ? { ...n, lu: true } : n)));
  }

  marquerToutesLues(): void {
    this.db.setNotifications((arr) => arr.map((n) => ({ ...n, lu: true })));
  }

  mettreAJourGabarit(gabarit: GabaritNotification): Observable<void> {
    return simulerAppel(undefined, 350).pipe(
      tap(() => {
        this.db.setGabarits((arr) => arr.map((g) => (g.id === gabarit.id ? gabarit : g)));
        this.audit.enregistrer("Modification de gabarit de notification", "PARAMETRE", `Gabarit ${gabarit.evenement}/${gabarit.canal} mis à jour.`);
      }),
    );
  }
}
