export type MoyenPaiement = "OM" | "MoMo" | "SARA";

export const LIBELLES_MOYEN_PAIEMENT: Record<MoyenPaiement, string> = {
  OM: "Orange Money",
  MoMo: "MTN Mobile Money",
  SARA: "SARA (paiement Afriland)",
};

export type StatutPaiement = "en_attente" | "valide" | "rejete";

/** PAIEMENT — rattaché systématiquement à un dossier KYC (EF-PAY-05). */
export interface Paiement {
  id: string;
  dossierId: string;
  montant: number;
  devise: string;
  moyen: MoyenPaiement;
  statut: StatutPaiement;
  referenceRecu?: string;
  uriRecuMinIO?: string;
  dateCreation: string;
  dateValidation?: string;
}

export type StatutTransaction = "succes" | "en_attente" | "echec";

export const LIBELLES_STATUT_TRANSACTION: Record<StatutTransaction, string> = {
  succes: "Succès",
  en_attente: "En attente",
  echec: "Échec",
};

/** TRANSACTION — flux temps réel par partenaire (EF-TRX). */
export interface Transaction {
  id: string;
  reference: string;
  partenaireId: string;
  dossierId?: string;
  payeur?: string;
  montant: number;
  devise: string;
  moyen: MoyenPaiement;
  statut: StatutTransaction;
  horodatage: string;
}
