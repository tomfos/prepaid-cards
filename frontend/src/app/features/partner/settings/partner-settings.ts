import { Component, computed, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { AuthService, PartenaireService } from "../../../core/services";
import { AppIcon, PageHeader, ToastService } from "../../../shared/components";

type OngletParametres = "marque" | "notifications" | "securite";

const COULEURS = ["#c8102e", "#2a78d6", "#008300", "#4a3aa7", "#eb6834", "#0b0b0b", "#1baf7a"];

@Component({
  selector: "app-partner-settings",
  imports: [FormsModule, AppIcon, PageHeader],
  templateUrl: "./partner-settings.html",
  styleUrl: "./partner-settings.scss",
})
export class PartnerSettings {
  private readonly auth = inject(AuthService);
  private readonly partenaireService = inject(PartenaireService);
  private readonly toast = inject(ToastService);

  readonly onglet = signal<OngletParametres>("marque");
  readonly COULEURS = COULEURS;

  readonly partenaireId = computed(() => this.auth.session()?.partenaireId ?? "");
  readonly partenaire = computed(() => this.partenaireService.parId(this.partenaireId())());

  readonly couleurSelectionnee = signal(COULEURS[0]);

  notifEmail = true;
  notifSms = true;
  notifInApp = true;

  enregistrerMarque(): void {
    this.toast.succes("Identité visuelle mise à jour.");
  }

  enregistrerNotifications(): void {
    this.toast.succes("Préférences de notifications enregistrées.");
  }

  enregistrerSecurite(): void {
    this.toast.succes("Paramètres de sécurité mis à jour.");
  }
}
