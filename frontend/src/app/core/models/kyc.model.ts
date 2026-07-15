export type StatutDossierKYC =
  | "soumis"
  | "paye"
  | "active"
  | "rejete";

export const LIBELLES_STATUT_DOSSIER: Record<StatutDossierKYC, string> = {
  soumis: "Soumis",
  paye: "Payé",
  active: "Carte activée",
  rejete: "Rejeté",
};

export type CanalOrigine = "banque" | "agence" | "EMF" | "FinTech";

export interface EtapeHistoriqueDossier {
  statut: StatutDossierKYC;
  horodatage: string;
  auteur: string;
}

/**
 * DOSSIER_KYC — cœur du cloisonnement multi-partenaire : chaque dossier porte
 * l'index de son partenaire d'origine (EF-KYC-04, EF-GTW-03, EF-PRT-06).
 */
export interface DossierKYC {
  id: string;
  reference: string;
  clientId: string;
  partenaireId: string;
  canalOrigine: CanalOrigine;
  statut: StatutDossierKYC;
  dateSoumission: string;
  documentIds: string[];
  paiementId?: string;
  carteId?: string;
  motifRejet?: string;
  historique: EtapeHistoriqueDossier[];
}

export type TypeDocument = "selfie" | "cni_recto" | "cni_verso" | "recu";

export const LIBELLES_TYPE_DOCUMENT: Record<TypeDocument, string> = {
  selfie: "Photo (selfie)",
  cni_recto: "CNI — recto",
  cni_verso: "CNI — verso",
  recu: "Reçu de paiement",
};

export type StatutRapatriement = "en_attente" | "rapatrie" | "echec";

/**
 * DOCUMENT — la base ne stocke jamais le fichier lui-même (EF-DOC-06) :
 * uniquement l'URI MinIO puis la référence NAS (chemin sur le partage
 * réseau), avec empreinte d'intégrité.
 */
export interface DocumentKYC {
  id: string;
  dossierId: string;
  type: TypeDocument;
  uriMinIO: string;
  referenceNAS?: string;
  empreinte: string;
  statutRapatriement: StatutRapatriement;
  dateDepot: string;
  dateRapatriement?: string;
  tailleKo: number;
  bucket: string;
}
