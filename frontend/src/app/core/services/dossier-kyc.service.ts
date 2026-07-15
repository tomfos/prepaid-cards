import { Injectable, computed, inject } from "@angular/core";
import { Observable } from "rxjs";
import { tap } from "rxjs/operators";
import { MockDbService } from "./mock-db.service";
import { JournalAuditService } from "./journal-audit.service";
import { NotificationService } from "./notification.service";
import { Client, CanalOrigine, DossierKYC, DocumentKYC, TypeDocument } from "../models";
import { genererId, isoMaintenant, simulerAppel } from "../utils";

export interface SoumissionKycInput {
  nom: string;
  prenom: string;
  numeroCNI: string;
  telephone: string;
  email: string;
  partenaireId: string;
  canalOrigine: CanalOrigine;
  /** Data URLs des captures (selfie / CNI recto / verso) — jamais persistées telles quelles, seule la référence MinIO simulée est conservée. */
  documentsCaptures: Partial<Record<Extract<TypeDocument, "selfie" | "cni_recto" | "cni_verso">, string>>;
}

/** Souscription et gestion des dossiers KYC (EF-KYC). */
@Injectable({ providedIn: "root" })
export class DossierKycService {
  private readonly db = inject(MockDbService);
  private readonly audit = inject(JournalAuditService);
  private readonly notifications = inject(NotificationService);

  readonly dossiers = this.db.dossiers;

  parId(id: string) {
    return computed(() => this.dossiers().find((d) => d.id === id));
  }

  parReference(reference: string) {
    return computed(() => this.dossiers().find((d) => d.reference.toLowerCase() === reference.trim().toLowerCase()));
  }

  parPartenaire(partenaireId: string) {
    return computed(() => this.dossiers().filter((d) => d.partenaireId === partenaireId));
  }

  documentsDe(dossierId: string) {
    return computed(() => this.db.documents().filter((d) => d.dossierId === dossierId));
  }

  clientDe(dossier: DossierKYC): Client | undefined {
    return this.db.clients().find((c) => c.id === dossier.clientId);
  }

  partenaireDe(dossier: DossierKYC) {
    return this.db.partenaires().find((p) => p.id === dossier.partenaireId);
  }

  /** EF-KYC-07 — recherche rapide par nom, CNI ou référence, disponible aux profils habilités. */
  rechercher(requete: string, dossiers: DossierKYC[] = this.dossiers()): DossierKYC[] {
    const q = requete.trim().toLowerCase();
    if (!q) return dossiers;
    return dossiers.filter((d) => {
      const client = this.clientDe(d);
      return (
        d.reference.toLowerCase().includes(q) ||
        client?.numeroCNI.toLowerCase().includes(q) ||
        `${client?.prenom} ${client?.nom}`.toLowerCase().includes(q)
      );
    });
  }

  /** EF-KYC-01 à EF-KYC-06 : saisie KYC + dépôt immédiat des documents dans MinIO (simulé). */
  soumettre(input: SoumissionKycInput): Observable<DossierKYC> {
    const client: Client = {
      id: genererId(),
      nom: input.nom,
      prenom: input.prenom,
      numeroCNI: input.numeroCNI,
      telephone: input.telephone,
      email: input.email,
      dateCreation: isoMaintenant(),
    };

    const dateSoumission = isoMaintenant();
    const compteur = this.dossiers().length + 1;
    const reference = `KYC-${new Date().getFullYear()}-${String(compteur).padStart(6, "0")}`;
    const dossierId = genererId();
    const partenaire = this.db.partenaires().find((p) => p.id === input.partenaireId);
    const bucket = `kyc-${(partenaire?.codePartenaire ?? "banque").toLowerCase()}`;

    const documents: DocumentKYC[] = (Object.entries(input.documentsCaptures) as [TypeDocument, string][])
      .filter(([, data]) => !!data)
      .map(([type]) => ({
        id: genererId(),
        dossierId,
        type,
        uriMinIO: `s3://${bucket}/${new Date().getFullYear()}/${String(new Date().getMonth() + 1).padStart(2, "0")}/${reference}/${type}.jpg`,
        empreinte: `sha256:${crypto.randomUUID().replace(/-/g, "")}`,
        statutRapatriement: "en_attente",
        dateDepot: dateSoumission,
        tailleKo: Math.floor(200 + Math.random() * 1800),
        bucket,
      }));

    const dossier: DossierKYC = {
      id: dossierId,
      reference,
      clientId: client.id,
      partenaireId: input.partenaireId,
      canalOrigine: input.canalOrigine,
      statut: "soumis",
      dateSoumission,
      documentIds: documents.map((d) => d.id),
      historique: [{ statut: "soumis", horodatage: dateSoumission, auteur: `${input.prenom} ${input.nom}` }],
    };

    return simulerAppel(dossier, 700).pipe(
      tap((d) => {
        this.db.setClients((arr) => [client, ...arr]);
        this.db.setDocuments((arr) => [...documents, ...arr]);
        this.db.setDossiers((arr) => [d, ...arr]);
        this.audit.enregistrer("Soumission de dossier KYC", "DOSSIER_KYC", `Dossier ${reference} soumis via ${input.canalOrigine}.`, input.partenaireId);
        this.notifications.envoyer("client", client.id, `${client.prenom} ${client.nom}`, "dossier_soumis", "in_app", `Votre dossier ${reference} a bien été reçu.`);
        this.notifications.envoyer("client", client.id, `${client.prenom} ${client.nom}`, "dossier_soumis", "email", `Bonjour ${client.prenom}, votre dossier ${reference} a été soumis avec succès.`);
      }),
    );
  }

  rejeter(dossierId: string, motif: string, auteur: string): Observable<void> {
    return simulerAppel(undefined, 400).pipe(
      tap(() => {
        this.db.setDossiers((arr) =>
          arr.map((d) =>
            d.id === dossierId
              ? { ...d, statut: "rejete", motifRejet: motif, historique: [...d.historique, { statut: "rejete", horodatage: isoMaintenant(), auteur }] }
              : d,
          ),
        );
        const d = this.parId(dossierId)();
        if (d) {
          const client = this.clientDe(d);
          if (client) this.notifications.envoyer("client", client.id, `${client.prenom} ${client.nom}`, "dossier_rejete", "email", `Bonjour ${client.prenom}, votre dossier ${d.reference} nécessite une correction : ${motif}.`);
        }
        this.audit.enregistrer("Rejet de dossier KYC", "DOSSIER_KYC", `Motif : ${motif} (par ${auteur}).`);
      }),
    );
  }

  lierPaiement(dossierId: string, paiementId: string): void {
    this.db.setDossiers((arr) => arr.map((d) => (d.id === dossierId ? { ...d, paiementId, statut: "paye" } : d)));
  }
}
