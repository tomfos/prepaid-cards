import { DatePipe } from "@angular/common";
import { Component, computed, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { RouterLink } from "@angular/router";
import { AuthService, DossierKycService, ExportExcelService, PartenaireService } from "../../../core/services";
import { LIBELLES_TYPE_PARTENAIRE, Partenaire, TypePartenaire } from "../../../core/models";
import { badgePartenaire, formaterDateHeure } from "../../../core/utils";
import { AppIcon, ConfirmDialogService, PageHeader, StatusBadge, TableShell, ToastService } from "../../../shared/components";

@Component({
  selector: "app-partners-list",
  imports: [FormsModule, RouterLink, DatePipe, AppIcon, PageHeader, StatusBadge, TableShell],
  templateUrl: "./partners-list.html",
  styleUrl: "./partners-list.scss",
})
export class PartnersList {
  private readonly partenaireService = inject(PartenaireService);
  private readonly dossierKyc = inject(DossierKycService);
  private readonly auth = inject(AuthService);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);
  private readonly exportExcel = inject(ExportExcelService);

  readonly recherche = signal("");
  readonly filtreType = signal<TypePartenaire | "">("");

  readonly peutGerer = computed(() => this.auth.aLaPermission("partenaire.gerer"));
  readonly LIBELLES_TYPE = LIBELLES_TYPE_PARTENAIRE;
  readonly badgePartenaire = badgePartenaire;

  readonly filtres = computed(() => {
    let liste = this.partenaireService.partenaires().filter((p) => p.statut !== "supprime");
    if (this.filtreType()) liste = liste.filter((p) => p.type === this.filtreType());
    const q = this.recherche().trim().toLowerCase();
    if (q) liste = liste.filter((p) => p.nom.toLowerCase().includes(q) || p.raisonSociale.toLowerCase().includes(q));
    return liste;
  });

  /** Cartes vendues = dossiers de ce partenaire dont le paiement est validé (l'activation a lieu dans AgentPortal). */
  cartesVendues(partenaireId: string): number {
    return this.dossierKyc.parPartenaire(partenaireId)().filter((d) => d.statut === "paye" || d.statut === "active").length;
  }

  async suspendre(p: Partenaire, evenement: Event): Promise<void> {
    evenement.stopPropagation();
    const ok = await this.confirmDialog.demander({
      titre: `Suspendre ${p.nom}`,
      message: "Les accès API et à la plateforme de ce partenaire seront immédiatement bloqués.",
      libelleConfirmer: "Suspendre",
      dangereux: true,
    });
    if (!ok) return;
    this.partenaireService.suspendre(p.id, "Suspension manuelle depuis le portail Banque").subscribe(() => {
      this.toast.succes(`${p.nom} a été suspendu.`);
    });
  }

  async reactiver(p: Partenaire, evenement: Event): Promise<void> {
    evenement.stopPropagation();
    this.partenaireService.reactiver(p.id).subscribe(() => this.toast.succes(`${p.nom} réactivé.`));
  }

  async supprimer(p: Partenaire, evenement: Event): Promise<void> {
    evenement.stopPropagation();
    const ok = await this.confirmDialog.demander({
      titre: `Supprimer ${p.nom}`,
      message: "Tous les tokens seront révoqués. Les données KYC déjà collectées restent conservées dans le NAS. Cette action est irréversible.",
      libelleConfirmer: "Supprimer définitivement",
      dangereux: true,
    });
    if (!ok) return;
    this.partenaireService.supprimer(p.id).subscribe(() => this.toast.succes(`${p.nom} supprimé.`));
  }

  exporter(): void {
    this.exportExcel.exporterListe(
      "partenaires",
      "Partenaires",
      this.filtres().map((p) => ({
        nom: p.nom,
        raison_sociale: p.raisonSociale,
        type: this.LIBELLES_TYPE[p.type],
        statut: p.statut,
        cartes_vendues: this.cartesVendues(p.id),
        contact: p.contact.nomContact,
        email: p.contact.emailContact,
        onboarding: formaterDateHeure(p.dateOnboarding),
      })),
    );
  }
}
