import { Injectable, computed, inject } from "@angular/core";
import { MockDbService } from "./mock-db.service";
import { MetriqueService } from "./metrique.service";
import { DocumentService } from "./document.service";
import { CanalOrigine, DossierKYC, StatutDossierKYC } from "../models";

const LIBELLES_CANAL: Record<CanalOrigine, string> = {
  banque: "Direction Banque",
  agence: "Agences",
  EMF: "Établissements de Microfinance",
  FinTech: "FinTech",
};

function estMemeJour(iso: string, reference: Date): boolean {
  const d = new Date(iso);
  return d.getFullYear() === reference.getFullYear() && d.getMonth() === reference.getMonth() && d.getDate() === reference.getDate();
}

/** Une carte est considérée "vendue" dès que son paiement est validé — l'activation se fait dans AgentPortal, hors périmètre. */
function estVendu(d: DossierKYC): boolean {
  return d.statut === "paye" || d.statut === "active";
}

/** Horodatage auquel le dossier est devenu "vendu" (première entrée de statut "payé" dans l'historique). */
function dateVente(d: DossierKYC): string | undefined {
  return d.historique.find((h) => h.statut === "paye")?.horodatage;
}

export const OBJECTIF_CARTES = 1_000_000;

/**
 * Agrégations du tableau de bord décisionnel (EF-REP-01) : ventes, KYC,
 * transactions, activation, classement partenaires, service le plus
 * sollicité, état du rapatriement NAS. Tout est calculé en `computed()` à
 * partir du store réactif : toute mutation ailleurs dans l'app se répercute
 * instantanément ici, sans rechargement (EF-REP-03).
 */
@Injectable({ providedIn: "root" })
export class DashboardService {
  private readonly db = inject(MockDbService);
  private readonly metriques = inject(MetriqueService);
  private readonly documents = inject(DocumentService);

  /** Cartes vendues = dossiers dont le paiement a été validé (objectif §3 du cahier des charges : "vente" d'1M de cartes). */
  readonly cartesVendues = computed(() => this.db.dossiers().filter(estVendu).length);
  readonly progressionObjectif = computed(() => Math.min(100, (this.cartesVendues() / OBJECTIF_CARTES) * 100));

  /** Informationnel uniquement : l'activation a lieu dans AgentPortal, hors périmètre de cette plateforme. */
  readonly cartesActivees = computed(() => this.db.cartes().filter((c) => c.statut === "activee").length);

  readonly dossiersParStatut = computed(() => {
    const dossiers = this.db.dossiers();
    const statuts: StatutDossierKYC[] = ["soumis", "paye", "active", "rejete"];
    return statuts.map((statut) => ({ statut, total: dossiers.filter((d) => d.statut === statut).length }));
  });

  /** Délai moyen entre la soumission du dossier et la vente (paiement validé) — le dernier jalon propre à notre système. */
  readonly delaiMoyenTraitementJours = computed(() => {
    const dossiers = this.db.dossiers().filter(estVendu);
    if (dossiers.length === 0) return 0;
    const total = dossiers.reduce((somme, d) => {
      const vente = dateVente(d);
      if (!vente) return somme;
      const jours = (new Date(vente).getTime() - new Date(d.dateSoumission).getTime()) / 86_400_000;
      return somme + Math.max(0, jours);
    }, 0);
    return Math.round((total / dossiers.length) * 10) / 10;
  });

  readonly transactions30j = computed(() => {
    const seuil = Date.now() - 30 * 86_400_000;
    return this.db.transactions().filter((t) => new Date(t.horodatage).getTime() >= seuil);
  });

  readonly montantEncaisse = computed(() =>
    this.transactions30j()
      .filter((t) => t.statut === "succes")
      .reduce((s, t) => s + t.montant, 0),
  );

  readonly tauxSucces = computed(() => {
    const total = this.transactions30j().length;
    if (total === 0) return 0;
    const succes = this.transactions30j().filter((t) => t.statut === "succes").length;
    return Math.round((succes / total) * 1000) / 10;
  });

  readonly repartitionParStatutTransaction = computed(() => {
    const liste = this.transactions30j();
    return {
      succes: liste.filter((t) => t.statut === "succes").length,
      en_attente: liste.filter((t) => t.statut === "en_attente").length,
      echec: liste.filter((t) => t.statut === "echec").length,
    };
  });

  readonly ventesParJour = computed(() => {
    const jours = Array.from({ length: 14 }, (_, i) => {
      const date = new Date(Date.now() - (13 - i) * 86_400_000);
      date.setHours(0, 0, 0, 0);
      return date;
    });
    return jours.map((jour) => {
      const finJour = jour.getTime() + 86_400_000;
      const total = this.db
        .transactions()
        .filter((t) => t.statut === "succes" && new Date(t.horodatage).getTime() >= jour.getTime() && new Date(t.horodatage).getTime() < finJour)
        .reduce((s, t) => s + t.montant, 0);
      return { jour: jour.toISOString(), total };
    });
  });

  readonly classementPartenaires = computed(() => {
    const partenaires = this.db.partenaires();
    return partenaires
      .map((p) => {
        const transactionsP = this.db.transactions().filter((t) => t.partenaireId === p.id);
        const dossiersP = this.db.dossiers().filter((d) => d.partenaireId === p.id);
        return {
          partenaire: p,
          volumeTransactions: transactionsP.length,
          montantEncaisse: transactionsP.filter((t) => t.statut === "succes").reduce((s, t) => s + t.montant, 0),
          dossiers: dossiersP.length,
          cartesVendues: dossiersP.filter(estVendu).length,
        };
      })
      .sort((a, b) => b.montantEncaisse - a.montantEncaisse);
  });

  readonly activiteRecente = computed(() =>
    [...this.db.transactions()]
      .sort((a, b) => new Date(b.horodatage).getTime() - new Date(a.horodatage).getTime())
      .slice(0, 8),
  );

  readonly serviceLePlusSollicite = this.metriques.serviceLePlusSollicite;
  readonly metriquesServices = this.metriques.metriques;

  readonly etatRapatriement = computed(() => ({
    enAttente: this.documents.enAttenteRapatriement().length,
    rapatries: this.documents.rapatries().length,
    echecs: this.documents.enEchec().length,
  }));

  // ---- Comparaisons période sur période (donne du concret aux KPI) --------
  readonly transactions30jPrecedentes = computed(() => {
    const finPeriode = Date.now() - 30 * 86_400_000;
    const debutPeriode = Date.now() - 60 * 86_400_000;
    return this.db.transactions().filter((t) => {
      const h = new Date(t.horodatage).getTime();
      return h >= debutPeriode && h < finPeriode;
    });
  });

  readonly montantEncaissePeriodePrecedente = computed(() =>
    this.transactions30jPrecedentes()
      .filter((t) => t.statut === "succes")
      .reduce((s, t) => s + t.montant, 0),
  );

  readonly evolutionMontantPct = computed(() => {
    const precedent = this.montantEncaissePeriodePrecedente();
    if (precedent === 0) return this.montantEncaisse() > 0 ? 100 : 0;
    return Math.round(((this.montantEncaisse() - precedent) / precedent) * 1000) / 10;
  });

  readonly tauxSuccesPeriodePrecedente = computed(() => {
    const liste = this.transactions30jPrecedentes();
    if (liste.length === 0) return 0;
    return Math.round((liste.filter((t) => t.statut === "succes").length / liste.length) * 1000) / 10;
  });

  readonly evolutionTauxSuccesPts = computed(() => Math.round((this.tauxSucces() - this.tauxSuccesPeriodePrecedente()) * 10) / 10);

  readonly ventesAujourdhui = computed(() => {
    const aujourdhui = new Date();
    return this.db.dossiers().filter((d) => {
      const vente = dateVente(d);
      return vente && estMemeJour(vente, aujourdhui);
    }).length;
  });

  readonly ventesHier = computed(() => {
    const hier = new Date(Date.now() - 86_400_000);
    return this.db.dossiers().filter((d) => {
      const vente = dateVente(d);
      return vente && estMemeJour(vente, hier);
    }).length;
  });

  // ---- Ventilation des ventes par canal d'origine --------------------------
  readonly ventesParCanal = computed(() => {
    const vendus = this.db.dossiers().filter(estVendu);
    const total = vendus.length || 1;
    const canaux: CanalOrigine[] = ["banque", "agence", "EMF", "FinTech"];
    return canaux
      .map((canal) => {
        const nb = vendus.filter((d) => d.canalOrigine === canal).length;
        return { canal, libelle: LIBELLES_CANAL[canal], total: nb, pct: Math.round((nb / total) * 1000) / 10 };
      })
      .sort((a, b) => b.total - a.total);
  });

  // ---- Pouls temps réel : reflète la transaction la plus récente -----------
  readonly derniereActivite = computed(() => this.activiteRecente()[0]);

  readonly notificationsEnvoyees = computed(() => {
    const liste = this.db.notifications();
    return {
      total: liste.length,
      email: liste.filter((n) => n.canal === "email").length,
      sms: liste.filter((n) => n.canal === "sms").length,
      in_app: liste.filter((n) => n.canal === "in_app").length,
      tauxEchecPct: liste.length ? Math.round((liste.filter((n) => n.statutEnvoi === "echouee").length / liste.length) * 1000) / 10 : 0,
    };
  });
}
