import { DatePipe } from "@angular/common";
import { Component, computed, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { CredentialApiService, ExportExcelService, PartenaireService } from "../../../core/services";
import { badgeCredential, formaterDateHeure, ilYA } from "../../../core/utils";
import { AppIcon, ConfirmDialogService, PageHeader, StatusBadge, TableShell, ToastService } from "../../../shared/components";

@Component({
  selector: "app-tokens",
  imports: [FormsModule, DatePipe, AppIcon, PageHeader, StatusBadge, TableShell],
  templateUrl: "./tokens.html",
  styleUrl: "./tokens.scss",
})
export class Tokens {
  private readonly credentialService = inject(CredentialApiService);
  private readonly partenaireService = inject(PartenaireService);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);
  private readonly exportExcel = inject(ExportExcelService);

  readonly filtrePartenaire = signal("");
  readonly badgeCredential = badgeCredential;
  readonly formaterDate = formaterDateHeure;
  readonly ilYA = ilYA;

  readonly partenaires = this.partenaireService.partenaires;

  readonly credentials = computed(() => {
    let liste = this.credentialService.credentials();
    if (this.filtrePartenaire()) liste = liste.filter((c) => c.partenaireId === this.filtrePartenaire());
    return [...liste].sort((a, b) => new Date(b.dateEmission).getTime() - new Date(a.dateEmission).getTime());
  });

  partenaireNom(id: string): string {
    return this.partenaires().find((p) => p.id === id)?.nom ?? "—";
  }

  async faireRotation(id: string): Promise<void> {
    const ok = await this.confirmDialog.demander({
      titre: "Faire tourner ce token",
      message: "Un nouveau secret sera généré. L'ancien restera valide pendant une courte période de recouvrement avant invalidation.",
      libelleConfirmer: "Faire tourner",
    });
    if (!ok) return;
    this.credentialService.faireRotation(id).subscribe(() => this.toast.succes("Token régénéré avec succès."));
  }

  async revoquer(id: string): Promise<void> {
    const ok = await this.confirmDialog.demander({
      titre: "Révoquer ce token",
      message: "L'accès à la gateway sera immédiatement bloqué pour ce token. Cette action est irréversible.",
      libelleConfirmer: "Révoquer",
      dangereux: true,
    });
    if (!ok) return;
    this.credentialService.revoquer(id).subscribe(() => this.toast.info("Token révoqué immédiatement."));
  }

  exporter(): void {
    this.exportExcel.exporterListe(
      "tokens_api",
      "Tokens",
      this.credentials().map((c) => ({
        partenaire: this.partenaireNom(c.partenaireId),
        app_id: c.appId,
        statut: c.statut,
        date_emission: formaterDateHeure(c.dateEmission),
        date_expiration: formaterDateHeure(c.dateExpiration),
        derniere_utilisation: c.derniereUtilisation ? formaterDateHeure(c.derniereUtilisation) : "—",
      })),
    );
  }
}
