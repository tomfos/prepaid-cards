import { DecimalPipe } from "@angular/common";
import { Component, computed, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { AuthService, ExportExcelService, TransactionService } from "../../../core/services";
import { MoyenPaiement, StatutTransaction } from "../../../core/models";
import { badgeTransaction, formaterDateHeure } from "../../../core/utils";
import { AppIcon, PageHeader, Pagination, StatCard, StatusBadge, TableShell } from "../../../shared/components";

const TAILLE_PAGE = 12;

@Component({
  selector: "app-partner-transactions",
  imports: [FormsModule, DecimalPipe, AppIcon, PageHeader, StatCard, StatusBadge, TableShell, Pagination],
  templateUrl: "./partner-transactions.html",
  styleUrl: "./partner-transactions.scss",
})
export class PartnerTransactions {
  private readonly auth = inject(AuthService);
  private readonly transactionService = inject(TransactionService);
  private readonly exportExcel = inject(ExportExcelService);

  readonly partenaireId = computed(() => this.auth.session()?.partenaireId ?? "");

  readonly recherche = signal("");
  readonly filtreStatut = signal<StatutTransaction | "">("");
  readonly filtreMoyen = signal<MoyenPaiement | "">("");
  readonly page = signal(1);

  readonly badgeTransaction = badgeTransaction;
  readonly formaterDate = formaterDateHeure;

  readonly toutes = computed(() =>
    this.transactionService.filtrer({
      partenaireId: this.partenaireId(),
      statut: this.filtreStatut() || undefined,
      moyen: this.filtreMoyen() || undefined,
      recherche: this.recherche() || undefined,
    })(),
  );

  readonly pagines = computed(() => {
    const debut = (this.page() - 1) * TAILLE_PAGE;
    return this.toutes().slice(debut, debut + TAILLE_PAGE);
  });

  readonly encaisse = computed(() => this.toutes().filter((t) => t.statut === "succes").reduce((s, t) => s + t.montant, 0));
  readonly tauxSucces = computed(() => {
    const total = this.toutes().length;
    if (!total) return 0;
    return Math.round((this.toutes().filter((t) => t.statut === "succes").length / total) * 1000) / 10;
  });

  changerPage(p: number): void {
    this.page.set(p);
  }

  exporter(): void {
    this.exportExcel.exporterListe(
      "mes_transactions",
      "Transactions",
      this.toutes().map((t) => ({
        reference: t.reference,
        payeur: t.payeur ?? "—",
        moyen: t.moyen,
        montant: t.montant,
        statut: t.statut,
        date: formaterDateHeure(t.horodatage),
      })),
    );
  }
}
