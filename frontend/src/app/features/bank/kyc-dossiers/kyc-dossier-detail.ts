import { Component, computed, inject, input } from "@angular/core";
import { Router } from "@angular/router";
import { AuthService, CarteService, DossierKycService } from "../../../core/services";
import { LIBELLES_TYPE_DOCUMENT, panMasque } from "../../../core/models";
import { badgeDossier, badgeRapatriement, formaterDateHeure } from "../../../core/utils";
import { AppIcon, ConfirmDialogService, PageHeader, StatusBadge, ToastService } from "../../../shared/components";

@Component({
  selector: "app-kyc-dossier-detail",
  imports: [AppIcon, PageHeader, StatusBadge],
  templateUrl: "./kyc-dossier-detail.html",
  styleUrl: "./kyc-dossier-detail.scss",
})
export class KycDossierDetail {
  private readonly dossierKyc = inject(DossierKycService);
  private readonly carteService = inject(CarteService);
  private readonly auth = inject(AuthService);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);
  private readonly router = inject(Router);

  readonly id = input<string>("");

  readonly dossier = computed(() => this.dossierKyc.parId(this.id())());
  readonly client = computed(() => {
    const d = this.dossier();
    return d ? this.dossierKyc.clientDe(d) : undefined;
  });
  readonly partenaire = computed(() => {
    const d = this.dossier();
    return d ? this.dossierKyc.partenaireDe(d) : undefined;
  });
  readonly documents = computed(() => this.dossierKyc.documentsDe(this.id())());
  readonly carte = computed(() => this.carteService.parDossier(this.id())());
  readonly panAffiche = computed(() => {
    const c = this.carte();
    return c ? panMasque(c) : "";
  });

  readonly peutRejeter = computed(() => this.auth.aLaPermission("kyc.rejeter"));

  readonly LIBELLES_TYPE_DOCUMENT = LIBELLES_TYPE_DOCUMENT;
  readonly badgeDossier = badgeDossier;
  readonly badgeRapatriement = badgeRapatriement;
  readonly formaterDate = formaterDateHeure;

  async rejeter(): Promise<void> {
    const motif = prompt("Motif du rejet (visible par le client) :");
    if (!motif) return;
    const ok = await this.confirmDialog.demander({
      titre: "Rejeter ce dossier",
      message: `Le client sera notifié du motif : "${motif}".`,
      libelleConfirmer: "Rejeter",
      dangereux: true,
    });
    if (!ok) return;
    const session = this.auth.session();
    this.dossierKyc.rejeter(this.id(), motif, session?.nomAffiche ?? "Gestionnaire").subscribe(() => {
      this.toast.info("Dossier rejeté. Le client a été notifié du motif.");
    });
  }

  retour(): void {
    this.router.navigateByUrl("/banque/dossiers-kyc");
  }
}
