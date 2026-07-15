import { DecimalPipe } from "@angular/common";
import { Component, computed, inject } from "@angular/core";
import { RouterLink } from "@angular/router";
import { AuthService, DashboardService, ExportExcelService, OBJECTIF_CARTES } from "../../../core/services";
import { badgeDossier, badgePartenaire, formaterDateHeure, ilYA } from "../../../core/utils";
import {
  AppIcon,
  BarChart,
  DonutChart,
  KpiProgress,
  PageHeader,
  StatCard,
  StatusBadge,
  TableShell,
} from "../../../shared/components";
import { LIBELLES_STATUT_DOSSIER, LIBELLES_STATUT_TRANSACTION } from "../../../core/models";

const FORMATEUR_JOUR_LONG = new Intl.DateTimeFormat("fr-FR", { weekday: "long", day: "numeric", month: "long" });
const FORMATEUR_HEURE = new Intl.DateTimeFormat("fr-FR", { hour: "2-digit", minute: "2-digit" });

@Component({
  selector: "app-dashboard",
  imports: [DecimalPipe, RouterLink, AppIcon, StatCard, KpiProgress, BarChart, DonutChart, PageHeader, StatusBadge, TableShell],
  templateUrl: "./dashboard.html",
  styleUrl: "./dashboard.scss",
})
export class Dashboard {
  private readonly dash = inject(DashboardService);
  private readonly auth = inject(AuthService);
  private readonly exportExcel = inject(ExportExcelService);

  readonly OBJECTIF = OBJECTIF_CARTES;

  readonly cartesVendues = this.dash.cartesVendues;
  readonly montantEncaisse = this.dash.montantEncaisse;
  readonly tauxSucces = this.dash.tauxSucces;
  readonly delaiMoyen = this.dash.delaiMoyenTraitementJours;
  readonly serviceLePlusSollicite = this.dash.serviceLePlusSollicite;
  readonly etatRapatriement = this.dash.etatRapatriement;
  readonly notificationsEnvoyees = this.dash.notificationsEnvoyees;
  readonly activiteRecente = this.dash.activiteRecente;
  readonly classementPartenaires = this.dash.classementPartenaires;
  readonly metriquesServices = this.dash.metriquesServices;
  readonly ventesParCanal = this.dash.ventesParCanal;
  readonly derniereActivite = this.dash.derniereActivite;

  readonly evolutionMontantPct = this.dash.evolutionMontantPct;
  readonly evolutionTauxSuccesPts = this.dash.evolutionTauxSuccesPts;
  readonly ventesAujourdhui = this.dash.ventesAujourdhui;
  readonly ventesHier = this.dash.ventesHier;

  readonly evolutionVentesPct = computed(() => {
    const hier = this.ventesHier();
    if (hier === 0) return this.ventesAujourdhui() > 0 ? 100 : 0;
    return Math.round(((this.ventesAujourdhui() - hier) / hier) * 1000) / 10;
  });

  readonly prenomUtilisateur = computed(() => {
    const nom = this.auth.session()?.nomAffiche ?? "";
    return nom.split(" ")[0]?.replace(/\b\w/, (c) => c.toUpperCase()) || "";
  });

  readonly dateAujourdhui = computed(() => {
    const texte = FORMATEUR_JOUR_LONG.format(new Date());
    return texte.charAt(0).toUpperCase() + texte.slice(1);
  });

  readonly heureActuelle = computed(() => FORMATEUR_HEURE.format(new Date()));

  readonly phraseResume = computed(() => {
    const nb = this.ventesAujourdhui();
    const restant = this.OBJECTIF - this.cartesVendues();
    if (nb === 0) {
      return `Aucune carte vendue pour l'instant aujourd'hui — ${new Intl.NumberFormat("fr-FR").format(restant)} restent à vendre pour atteindre l'objectif d'un million.`;
    }
    const evolution = this.evolutionVentesPct();
    const tendanceTexte = evolution > 0 ? `, soit ${evolution}% de plus qu'hier` : evolution < 0 ? `, soit ${Math.abs(evolution)}% de moins qu'hier` : " comme hier";
    return `${nb} carte${nb > 1 ? "s" : ""} vendue${nb > 1 ? "s" : ""} aujourd'hui${tendanceTexte}. Il reste ${new Intl.NumberFormat("fr-FR").format(restant)} cartes pour atteindre l'objectif d'un million.`;
  });

  readonly ventesParJourGraph = computed(() =>
    this.dash.ventesParJour().map((p) => ({
      label: new Intl.DateTimeFormat("fr-FR", { day: "2-digit", month: "2-digit" }).format(new Date(p.jour)),
      valeur: p.total,
    })),
  );

  readonly dossiersParStatutGraph = computed(() =>
    this.dash.dossiersParStatut().map((d) => ({
      label: LIBELLES_STATUT_DOSSIER[d.statut],
      valeur: d.total,
      tone: badgeDossier(d.statut).tone,
    })),
  );

  readonly repartitionTransactionsGraph = computed(() => {
    const r = this.dash.repartitionParStatutTransaction();
    return [
      { label: LIBELLES_STATUT_TRANSACTION.succes, valeur: r.succes, tone: "success" as const },
      { label: LIBELLES_STATUT_TRANSACTION.en_attente, valeur: r.en_attente, tone: "warning" as const },
      { label: LIBELLES_STATUT_TRANSACTION.echec, valeur: r.echec, tone: "critical" as const },
    ];
  });

  formaterDate(iso: string): string {
    return formaterDateHeure(iso);
  }
  ilYA(iso: string): string {
    return ilYA(iso);
  }
  badgePartenaire = badgePartenaire;

  couleurCanal(index: number): string {
    return ["var(--chart-4)", "var(--chart-5)", "var(--chart-6)", "var(--chart-8)"][index % 4];
  }

  exporterVueEnsemble(): void {
    this.exportExcel.exporter("tableau_de_bord_afriland", [
      {
        nom: "KPI",
        lignes: [
          { indicateur: "Cartes vendues", valeur: this.cartesVendues() },
          { indicateur: "Objectif", valeur: this.OBJECTIF },
          { indicateur: "Montant encaissé (30j, XAF)", valeur: this.montantEncaisse() },
          { indicateur: "Évolution montant encaissé (%)", valeur: this.evolutionMontantPct() },
          { indicateur: "Taux de succès (%)", valeur: this.tauxSucces() },
          { indicateur: "Délai moyen de traitement (jours)", valeur: this.delaiMoyen() },
          { indicateur: "Ventes aujourd'hui", valeur: this.ventesAujourdhui() },
        ],
      },
      {
        nom: "Ventes par canal",
        lignes: this.ventesParCanal().map((c) => ({ canal: c.libelle, cartes_vendues: c.total, part_pct: c.pct })),
      },
      {
        nom: "Classement partenaires",
        lignes: this.classementPartenaires().map((c) => ({
          partenaire: c.partenaire.nom,
          type: c.partenaire.type,
          transactions: c.volumeTransactions,
          montant_encaisse_xaf: c.montantEncaisse,
          dossiers: c.dossiers,
          cartes_vendues: c.cartesVendues,
        })),
      },
      {
        nom: "Métriques services",
        lignes: this.metriquesServices().map((m) => ({
          service: m.service,
          appels_par_minute: m.appelsParMinute,
          temps_reponse_moyen_ms: m.tempsReponseMoyenMs,
          taux_erreur_pct: m.tauxErreurPct,
        })),
      },
    ]);
  }
}
