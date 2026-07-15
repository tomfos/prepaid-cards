import { DecimalPipe } from "@angular/common";
import { Component, computed, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { ExportExcelService, PartenaireService, TransactionService } from "../../../core/services";
import { MoyenPaiement, StatutTransaction } from "../../../core/models";
import { badgeTransaction, formaterDateHeure } from "../../../core/utils";
import { AppIcon, PageHeader, Pagination, StatCard, StatusBadge, TableShell } from "../../../shared/components";

const TAILLE_PAGE = 12;

@Component({
  selector: "app-transactions-page",
  imports: [FormsModule, DecimalPipe, AppIcon, PageHeader, StatCard, StatusBadge, TableShell, Pagination],
  templateUrl: "./transactions.html",
  styleUrl: "./transactions.scss",
})
export class TransactionsPage {
  private readonly transactionService = inject(TransactionService);
  private readonly partenaireService = inject(PartenaireService);
  private readonly exportExcel = inject(ExportExcelService);

  readonly recherche = signal("");
  readonly filtrePartenaire = signal("");
  readonly filtreStatut = signal<StatutTransaction | "">("");
  readonly filtreMoyen = signal<MoyenPaiement | "">("");
  readonly page = signal(1);

  readonly partenaires = this.partenaireService.partenaires;
  readonly badgeTransaction = badgeTransaction;
  readonly formaterDate = formaterDateHeure;

  readonly toutes = computed(() =>
    this.transactionService.filtrer({
      partenaireId: this.filtrePartenaire() || undefined,
      statut: this.filtreStatut() || undefined,
      moyen: this.filtreMoyen() || undefined,
      recherche: this.recherche() || undefined,
    })(),
  );

  readonly pagines = computed(() => {
    const debut = (this.page() - 1) * TAILLE_PAGE;
    return this.toutes().slice(debut, debut + TAILLE_PAGE);
  });

  readonly volume = computed(() => this.toutes().length);
  readonly encaisse = computed(() => this.toutes().filter((t) => t.statut === "succes").reduce((s, t) => s + t.montant, 0));
  readonly tauxSucces = computed(() => {
    const total = this.toutes().length;
    if (!total) return 0;
    return Math.round((this.toutes().filter((t) => t.statut === "succes").length / total) * 1000) / 10;
  });
  readonly enAttente = computed(() => this.toutes().filter((t) => t.statut === "en_attente").length);

  partenaireNom(id: string): string {
    return this.partenaires().find((p) => p.id === id)?.nom ?? "—";
  }

  changerPage(p: number): void {
    this.page.set(p);
  }

  exporter(): void {
    this.exportExcel.exporterListe(
      "transactions",
      "Transactions",
      this.toutes().map((t) => ({
        reference: t.reference,
        partenaire: this.partenaireNom(t.partenaireId),
        payeur: t.payeur ?? "—",
        moyen: t.moyen,
        montant: t.montant,
        devise: t.devise,
        statut: t.statut,
        date: formaterDateHeure(t.horodatage),
      })),
    );
  }
}
