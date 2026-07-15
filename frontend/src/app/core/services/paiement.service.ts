import { Injectable, computed, inject } from "@angular/core";
import { Observable } from "rxjs";
import { tap } from "rxjs/operators";
import { MockDbService } from "./mock-db.service";
import { JournalAuditService } from "./journal-audit.service";
import { NotificationService } from "./notification.service";
import { DossierKycService } from "./dossier-kyc.service";
import { TransactionService } from "./transaction.service";
import { MoyenPaiement, Paiement } from "../models";
import { genererId, isoMaintenant, simulerAppel } from "../utils";

export interface SoumissionPaiementInput {
  dossierId: string;
  montant: number;
  moyen: MoyenPaiement;
  /** Pour SARA : référence du reçu déposé par le client, en attendant l'exposition des API (EF-PAY-03). */
  referenceRecu?: string;
}

/** Paiement du montant confirmé (EF-PAY) : OM, MoMo, ou SARA (parcours guidé transitoire). */
@Injectable({ providedIn: "root" })
export class PaiementService {
  private readonly db = inject(MockDbService);
  private readonly audit = inject(JournalAuditService);
  private readonly notifications = inject(NotificationService);
  private readonly dossiers = inject(DossierKycService);
  private readonly transactions = inject(TransactionService);

  readonly paiements = this.db.paiements;

  parDossier(dossierId: string) {
    return computed(() => this.paiements().find((p) => p.dossierId === dossierId));
  }

  soumettre(input: SoumissionPaiementInput): Observable<Paiement> {
    // SARA : le paiement reste "en attente" tant que la banque n'a pas vérifié le reçu (parcours transitoire).
    const statut = input.moyen === "SARA" ? "en_attente" : "valide";
    const paiement: Paiement = {
      id: genererId(),
      dossierId: input.dossierId,
      montant: input.montant,
      devise: "XAF",
      moyen: input.moyen,
      statut,
      referenceRecu: input.referenceRecu,
      dateCreation: isoMaintenant(),
      dateValidation: statut === "valide" ? isoMaintenant() : undefined,
    };

    return simulerAppel(paiement, 900).pipe(
      tap((p) => {
        this.db.setPaiements((arr) => [p, ...arr]);
        const dossier = this.dossiers.parId(input.dossierId)();
        if (!dossier) return;

        const client = this.dossiers.clientDe(dossier);
        const nomClient = client ? `${client.prenom} ${client.nom}` : "Client";

        if (statut === "valide") {
          this.dossiers.lierPaiement(input.dossierId, p.id);
          if (client) this.notifications.envoyer("client", client.id, nomClient, "paiement_recu", "sms", `Paiement de ${p.montant} XAF confirmé pour le dossier ${dossier.reference}. Merci.`);
          this.transactions.enregistrer(dossier.partenaireId, dossier.id, nomClient, p.montant, p.moyen, "succes");
        } else {
          if (client) this.notifications.envoyer("client", client.id, nomClient, "recu_sara_a_verifier", "in_app", `Votre reçu SARA pour le dossier ${dossier.reference} a été transmis et est en cours de vérification.`);
          this.transactions.enregistrer(dossier.partenaireId, dossier.id, nomClient, p.montant, p.moyen, "en_attente");
        }
        this.audit.enregistrer("Paiement soumis", "PAIEMENT", `${p.montant} XAF via ${p.moyen} pour le dossier ${dossier.reference}.`, dossier.partenaireId);
      }),
    );
  }

  /** Vérification manuelle d'un reçu SARA par la banque (EF-PAY-03). */
  validerRecuSara(paiementId: string, auteur: string): Observable<void> {
    return simulerAppel(undefined, 500).pipe(
      tap(() => {
        const paiement = this.paiements().find((p) => p.id === paiementId);
        if (!paiement) return;
        this.db.setPaiements((arr) => arr.map((p) => (p.id === paiementId ? { ...p, statut: "valide", dateValidation: isoMaintenant() } : p)));
        this.dossiers.lierPaiement(paiement.dossierId, paiementId);
        this.audit.enregistrer("Validation de reçu SARA", "PAIEMENT", `Reçu SARA validé par ${auteur}.`);
      }),
    );
  }
}
