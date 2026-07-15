import { DecimalPipe } from "@angular/common";
import { Component, computed, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { AuthService, CommandeCartesService, DossierKycService } from "../../../core/services";
import { badgeCommande, formaterDateHeure } from "../../../core/utils";
import { AppIcon, FieldHelp, Modal, PageHeader, StatCard, StatusBadge, ToastService } from "../../../shared/components";

@Component({
  selector: "app-card-orders",
  imports: [FormsModule, DecimalPipe, AppIcon, FieldHelp, Modal, PageHeader, StatCard, StatusBadge],
  templateUrl: "./card-orders.html",
  styleUrl: "./card-orders.scss",
})
export class CardOrders {
  private readonly auth = inject(AuthService);
  private readonly commandeService = inject(CommandeCartesService);
  private readonly dossierKyc = inject(DossierKycService);
  private readonly toast = inject(ToastService);

  readonly partenaireId = computed(() => this.auth.session()?.partenaireId ?? "");
  readonly commandes = computed(() =>
    [...this.commandeService.parPartenaire(this.partenaireId())()].sort((a, b) => new Date(b.dateCommande).getTime() - new Date(a.dateCommande).getTime()),
  );
  readonly stockRestant = computed(() => this.commandeService.stockRestant(this.partenaireId())());
  readonly totalCommande = computed(() => this.commandes().reduce((s, c) => s + c.quantite, 0));
  readonly totalActivees = computed(() => this.commandes().reduce((s, c) => s + c.quantiteActivee, 0));
  /** Cartes vendues = dossiers dont le paiement est validé (l'activation a lieu dans AgentPortal, hors périmètre). */
  readonly totalVendues = computed(
    () => this.dossierKyc.parPartenaire(this.partenaireId())().filter((d) => d.statut === "paye" || d.statut === "active").length,
  );

  readonly badgeCommande = badgeCommande;
  readonly formaterDate = formaterDateHeure;

  readonly modalOuverte = signal(false);
  readonly enCours = signal(false);
  quantite = 1000;

  ouvrirModal(): void {
    this.quantite = 1000;
    this.modalOuverte.set(true);
  }

  passerCommande(): void {
    if (this.quantite < 1) return;
    this.enCours.set(true);
    this.commandeService.passerCommande(this.partenaireId(), this.quantite).subscribe(() => {
      this.enCours.set(false);
      this.modalOuverte.set(false);
      this.toast.succes(`Commande de ${this.quantite} cartes enregistrée.`);
    });
  }
}
