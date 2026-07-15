import { Component, computed, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { RouterLink } from "@angular/router";
import { AuthService, DossierKycService, ExportExcelService, PartenaireService } from "../../../core/services";
import { LIBELLES_STATUT_DOSSIER, StatutDossierKYC } from "../../../core/models";
import { badgeDossier, formaterDateHeure } from "../../../core/utils";
import { AppIcon, PageHeader, Pagination, StatusBadge, TableShell } from "../../../shared/components";

const TAILLE_PAGE = 10;
const STATUTS: StatutDossierKYC[] = ["soumis", "paye", "active", "rejete"];

@Component({
  selector: "app-my-dossiers",
  imports: [FormsModule, RouterLink, AppIcon, PageHeader, StatusBadge, TableShell, Pagination],
  templateUrl: "./my-dossiers.html",
  styleUrl: "./my-dossiers.scss",
})
export class MyDossiers {
  private readonly auth = inject(AuthService);
  private readonly dossierKyc = inject(DossierKycService);
  private readonly partenaireService = inject(PartenaireService);
  private readonly exportExcel = inject(ExportExcelService);

  readonly partenaireId = computed(() => this.auth.session()?.partenaireId ?? "");
  readonly codePartenaire = computed(() => this.partenaireService.parId(this.partenaireId())()?.codePartenaire ?? "");

  readonly recherche = signal("");
  readonly filtreStatut = signal<StatutDossierKYC | "">("");
  readonly page = signal(1);
  readonly LIBELLES_STATUT = LIBELLES_STATUT_DOSSIER;
  readonly STATUTS = STATUTS;
  readonly badgeDossier = badgeDossier;
  readonly formaterDate = formaterDateHeure;

  readonly filtres = computed(() => {
    let liste = this.dossierKyc.parPartenaire(this.partenaireId())();
    if (this.filtreStatut()) liste = liste.filter((d) => d.statut === this.filtreStatut());
    liste = this.dossierKyc.rechercher(this.recherche(), liste);
    return [...liste].sort((a, b) => new Date(b.dateSoumission).getTime() - new Date(a.dateSoumission).getTime());
  });

  readonly pagines = computed(() => {
    const debut = (this.page() - 1) * TAILLE_PAGE;
    return this.filtres().slice(debut, debut + TAILLE_PAGE);
  });

  clientNom(dossierId: string): string {
    const d = this.dossierKyc.dossiers().find((x) => x.id === dossierId);
    const c = d ? this.dossierKyc.clientDe(d) : undefined;
    return c ? `${c.prenom} ${c.nom}` : "";
  }

  changerPage(p: number): void {
    this.page.set(p);
  }

  exporter(): void {
    this.exportExcel.exporterListe(
      "mes_dossiers_kyc",
      "Dossiers",
      this.filtres().map((d) => ({
        reference: d.reference,
        client: this.clientNom(d.id),
        statut: this.LIBELLES_STATUT[d.statut],
        date_soumission: formaterDateHeure(d.dateSoumission),
      })),
    );
  }
}
