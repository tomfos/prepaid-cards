import { Component, computed, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { ExportExcelService, JournalAuditService } from "../../../core/services";
import { formaterDateHeure } from "../../../core/utils";
import { AppIcon, PageHeader, Pagination, TableShell } from "../../../shared/components";

const TAILLE_PAGE = 15;

@Component({
  selector: "app-audit-trail",
  imports: [FormsModule, AppIcon, PageHeader, TableShell, Pagination],
  templateUrl: "./audit-trail.html",
  styleUrl: "./audit-trail.scss",
})
export class AuditTrail {
  private readonly audit = inject(JournalAuditService);
  private readonly exportExcel = inject(ExportExcelService);

  readonly recherche = signal("");
  readonly page = signal(1);
  readonly formaterDate = formaterDateHeure;

  readonly filtres = computed(() => {
    const q = this.recherche().trim().toLowerCase();
    let liste = this.audit.entrees();
    if (q) liste = liste.filter((e) => e.action.toLowerCase().includes(q) || e.acteurNom.toLowerCase().includes(q) || e.entiteConcernee.toLowerCase().includes(q));
    return liste;
  });

  readonly pagines = computed(() => {
    const debut = (this.page() - 1) * TAILLE_PAGE;
    return this.filtres().slice(debut, debut + TAILLE_PAGE);
  });

  changerPage(p: number): void {
    this.page.set(p);
  }

  exporter(): void {
    this.exportExcel.exporterListe(
      "journal_audit",
      "Journal d'audit",
      this.filtres().map((e) => ({
        date: formaterDateHeure(e.horodatage),
        acteur: e.acteurNom,
        role: e.acteurRole,
        action: e.action,
        entite: e.entiteConcernee,
        detail: e.detail,
      })),
    );
  }
}
