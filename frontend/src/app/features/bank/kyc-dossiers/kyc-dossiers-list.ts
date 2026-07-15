import { Component, computed, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { RouterLink } from "@angular/router";
import { DossierKycService, ExportExcelService, PartenaireService } from "../../../core/services";
import { LIBELLES_STATUT_DOSSIER, StatutDossierKYC } from "../../../core/models";
import { badgeDossier, formaterDateHeure } from "../../../core/utils";
import { AppIcon, PageHeader, Pagination, StatusBadge, TableShell } from "../../../shared/components";

const TAILLE_PAGE = 10;
const STATUTS: StatutDossierKYC[] = ["soumis", "paye", "active", "rejete"];

@Component({
  selector: "app-kyc-dossiers-list",
  imports: [FormsModule, RouterLink, AppIcon, PageHeader, StatusBadge, TableShell, Pagination],
  templateUrl: "./kyc-dossiers-list.html",
  styleUrl: "./kyc-dossiers-list.scss",
})
export class KycDossiersList {
  private readonly dossierKyc = inject(DossierKycService);
  private readonly partenaireService = inject(PartenaireService);
  readonly STATUTS = STATUTS;
  private readonly exportExcel = inject(ExportExcelService);

  readonly recherche = signal("");
  readonly filtreStatut = signal<StatutDossierKYC | "">("");
  readonly filtrePartenaire = signal<string>("");
  readonly page = signal(1);

  readonly LIBELLES_STATUT = LIBELLES_STATUT_DOSSIER;
  readonly partenaires = this.partenaireService.partenaires;
  readonly badgeDossier = badgeDossier;
  readonly formaterDate = formaterDateHeure;

  readonly filtres = computed(() => {
    let liste = this.dossierKyc.dossiers();
    if (this.filtreStatut()) liste = liste.filter((d) => d.statut === this.filtreStatut());
    if (this.filtrePartenaire()) liste = liste.filter((d) => d.partenaireId === this.filtrePartenaire());
    liste = this.dossierKyc.rechercher(this.recherche(), liste);
    return [...liste].sort((a, b) => new Date(b.dateSoumission).getTime() - new Date(a.dateSoumission).getTime());
  });

  readonly pagines = computed(() => {
    const debut = (this.page() - 1) * TAILLE_PAGE;
    return this.filtres().slice(debut, debut + TAILLE_PAGE);
  });

  clientNom(dossierId: string): string {
    const d = this.dossierKyc.dossiers().find((x) => x.id === dossierId);
    if (!d) return "";
    const c = this.dossierKyc.clientDe(d);
    return c ? `${c.prenom} ${c.nom}` : "";
  }

  clientCni(dossierId: string): string {
    const d = this.dossierKyc.dossiers().find((x) => x.id === dossierId);
    if (!d) return "";
    return this.dossierKyc.clientDe(d)?.numeroCNI ?? "";
  }

  partenaireNom(id: string): string {
    return this.partenaires().find((p) => p.id === id)?.nom ?? "—";
  }

  changerPage(p: number): void {
    this.page.set(p);
  }

  exporter(): void {
    this.exportExcel.exporterListe(
      "dossiers_kyc",
      "Dossiers KYC",
      this.filtres().map((d) => ({
        reference: d.reference,
        client: this.clientNom(d.id),
        cni: this.clientCni(d.id),
        partenaire: this.partenaireNom(d.partenaireId),
        canal: d.canalOrigine,
        statut: this.LIBELLES_STATUT[d.statut],
        date_soumission: formaterDateHeure(d.dateSoumission),
      })),
    );
  }
}
