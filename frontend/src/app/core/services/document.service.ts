import { Injectable, computed, inject } from "@angular/core";
import { Observable } from "rxjs";
import { tap } from "rxjs/operators";
import { MockDbService } from "./mock-db.service";
import { JournalAuditService } from "./journal-audit.service";
import { isoMaintenant, simulerAppel } from "../utils";

/**
 * Stockage documentaire à deux étages (EF-DOC) : MinIO à la collecte, puis
 * rapatriement planifié vers un NAS (Network Attached Storage — partage de
 * fichiers en réseau, protocole NFS/SMB) hébergé dans les datacenters de la
 * banque, organisé en arborescence Partenaire → Année → Mois → Dossier. La
 * base ne stocke jamais les fichiers eux-mêmes (EF-DOC-06) — uniquement les
 * URI et empreintes, déjà portées par le modèle `DocumentKYC`.
 */
@Injectable({ providedIn: "root" })
export class DocumentService {
  private readonly db = inject(MockDbService);
  private readonly audit = inject(JournalAuditService);

  readonly documents = this.db.documents;

  parDossier(dossierId: string) {
    return computed(() => this.documents().filter((d) => d.dossierId === dossierId));
  }

  readonly enAttenteRapatriement = computed(() => this.documents().filter((d) => d.statutRapatriement === "en_attente"));
  readonly rapatries = computed(() => this.documents().filter((d) => d.statutRapatriement === "rapatrie"));
  readonly enEchec = computed(() => this.documents().filter((d) => d.statutRapatriement === "echec"));

  /** Simule l'exécution de la tâche planifiée de rapatriement MinIO -> NAS. */
  lancerRapatriement(): Observable<{ traites: number; echecs: number }> {
    const enAttente = this.enAttenteRapatriement();
    const echecs = Math.round(enAttente.length * 0.03);
    return simulerAppel({ traites: enAttente.length - echecs, echecs }, 1200).pipe(
      tap((resultat) => {
        let restants = echecs;
        this.db.setDocuments((arr) =>
          arr.map((d) => {
            if (d.statutRapatriement !== "en_attente") return d;
            if (restants > 0) {
              restants--;
              return { ...d, statutRapatriement: "echec" as const };
            }
            const dateDepot = new Date(d.dateDepot);
            const dossierPartenaire = d.bucket.replace("kyc-", "");
            return {
              ...d,
              statutRapatriement: "rapatrie" as const,
              referenceNAS: `/mnt/nas/kyc/${dossierPartenaire}/${dateDepot.getFullYear()}/${String(dateDepot.getMonth() + 1).padStart(2, "0")}/${d.dossierId}/${d.type}.jpg`,
              dateRapatriement: isoMaintenant(),
            };
          }),
        );
        this.audit.enregistrer(
          "Rapatriement NAS",
          "DOCUMENT",
          `${resultat.traites} document(s) rapatrié(s) vers le NAS, ${resultat.echecs} échec(s) journalisé(s) et programmé(s) pour nouvelle tentative.`,
        );
      }),
    );
  }
}
