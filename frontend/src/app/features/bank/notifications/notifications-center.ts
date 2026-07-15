import { Component, computed, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { NotificationService } from "../../../core/services";
import { LIBELLES_CANAL_NOTIFICATION, LIBELLES_EVENEMENT } from "../../../core/models";
import { badgeNotification, ilYA } from "../../../core/utils";
import { AppIcon, PageHeader, StatusBadge, TableShell, ToastService } from "../../../shared/components";

@Component({
  selector: "app-notifications-center",
  imports: [FormsModule, AppIcon, PageHeader, StatusBadge, TableShell],
  templateUrl: "./notifications-center.html",
  styleUrl: "./notifications-center.scss",
})
export class NotificationsCenter {
  private readonly notificationService = inject(NotificationService);
  private readonly toast = inject(ToastService);

  readonly onglet = signal<"historique" | "gabarits">("historique");
  readonly notifications = this.notificationService.notifications;
  readonly gabarits = this.notificationService.gabarits;

  readonly LIBELLES_EVENEMENT = LIBELLES_EVENEMENT;
  readonly LIBELLES_CANAL = LIBELLES_CANAL_NOTIFICATION;
  readonly badgeNotification = badgeNotification;
  readonly ilYA = ilYA;

  readonly nonLues = this.notificationService.nonLues;

  readonly historiqueTrie = computed(() => [...this.notifications()].slice(0, 60));

  marquerLue(id: string): void {
    this.notificationService.marquerLue(id);
  }

  marquerToutesLues(): void {
    this.notificationService.marquerToutesLues();
    this.toast.info("Toutes les notifications ont été marquées comme lues.");
  }

  basculerGabarit(id: string, actif: boolean): void {
    const gabarit = this.gabarits().find((g) => g.id === id);
    if (!gabarit) return;
    this.notificationService.mettreAJourGabarit({ ...gabarit, actif }).subscribe(() => {
      this.toast.succes(`Gabarit ${actif ? "activé" : "désactivé"}.`);
    });
  }
}
