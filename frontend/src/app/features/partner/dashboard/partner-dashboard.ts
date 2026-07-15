import { DecimalPipe } from "@angular/common";
import { Component, computed, inject } from "@angular/core";
import { RouterLink } from "@angular/router";
import { AuthService, CommandeCartesService, DossierKycService, TransactionService } from "../../../core/services";
import { ilYA } from "../../../core/utils";
import { AppIcon, StatCard } from "../../../shared/components";

const FORMATEUR_JOUR_LONG = new Intl.DateTimeFormat("fr-FR", { weekday: "long", day: "numeric", month: "long" });

function estMemeJour(iso: string, reference: Date): boolean {
  const d = new Date(iso);
  return d.getFullYear() === reference.getFullYear() && d.getMonth() === reference.getMonth() && d.getDate() === reference.getDate();
}

@Component({
  selector: "app-partner-dashboard",
  imports: [DecimalPipe, RouterLink, AppIcon, StatCard],
  templateUrl: "./partner-dashboard.html",
  styleUrl: "./partner-dashboard.scss",
})
export class PartnerDashboard {
  private readonly auth = inject(AuthService);
  private readonly dossierKyc = inject(DossierKycService);
  private readonly transactionService = inject(TransactionService);
  private readonly commandeService = inject(CommandeCartesService);

  readonly ilYA = ilYA;
  readonly session = this.auth.session;
  readonly partenaireId = computed(() => this.session()?.partenaireId ?? "");
  readonly partenaireNom = computed(() => this.session()?.partenaireNom ?? "");
  readonly prenomUtilisateur = computed(() => this.session()?.nomAffiche.split(" ")[0] ?? "");

  readonly dateAujourdhui = computed(() => {
    const texte = FORMATEUR_JOUR_LONG.format(new Date());
    return texte.charAt(0).toUpperCase() + texte.slice(1);
  });

  readonly dossiers = computed(() => this.dossierKyc.parPartenaire(this.partenaireId())());
  readonly transactionsToutes = computed(() => this.transactionService.filtrer({ partenaireId: this.partenaireId() })());
  readonly transactions30j = computed(() => {
    const seuil = Date.now() - 30 * 86_400_000;
    return this.transactionsToutes().filter((t) => new Date(t.horodatage).getTime() >= seuil);
  });
  readonly transactions30jPrecedentes = computed(() => {
    const fin = Date.now() - 30 * 86_400_000;
    const debut = Date.now() - 60 * 86_400_000;
    return this.transactionsToutes().filter((t) => {
      const h = new Date(t.horodatage).getTime();
      return h >= debut && h < fin;
    });
  });

  readonly montantEncaisse = computed(() => this.transactions30j().filter((t) => t.statut === "succes").reduce((s, t) => s + t.montant, 0));
  readonly montantEncaissePrecedent = computed(() => this.transactions30jPrecedentes().filter((t) => t.statut === "succes").reduce((s, t) => s + t.montant, 0));
  readonly evolutionMontantPct = computed(() => {
    const precedent = this.montantEncaissePrecedent();
    if (precedent === 0) return this.montantEncaisse() > 0 ? 100 : 0;
    return Math.round(((this.montantEncaisse() - precedent) / precedent) * 1000) / 10;
  });

  readonly tauxSucces = computed(() => {
    const total = this.transactions30j().length;
    if (!total) return 0;
    return Math.round((this.transactions30j().filter((t) => t.statut === "succes").length / total) * 1000) / 10;
  });
  /** Cartes vendues = dossiers dont le paiement est validé. L'activation a lieu dans AgentPortal, hors périmètre. */
  readonly cartesVendues = computed(() => this.dossiers().filter((d) => d.statut === "paye" || d.statut === "active").length);
  readonly stockRestant = computed(() => this.commandeService.stockRestant(this.partenaireId())());

  readonly dossiersAujourdhui = computed(() => {
    const aujourdhui = new Date();
    return this.dossiers().filter((d) => estMemeJour(d.dateSoumission, aujourdhui)).length;
  });

  readonly phraseResume = computed(() => {
    const nb = this.dossiersAujourdhui();
    const stock = this.stockRestant();
    const alerteStock = stock < 200 ? ` Pensez à recommander : il ne vous reste que ${stock} cartes en stock.` : "";
    if (nb === 0) {
      return `Aucune souscription reçue pour l'instant aujourd'hui.${alerteStock}`;
    }
    return `${nb} souscription${nb > 1 ? "s" : ""} reçue${nb > 1 ? "s" : ""} aujourd'hui via votre canal.${alerteStock}`;
  });

  readonly activiteRecente = computed(() => this.transactionsToutes().slice(0, 6));
}
