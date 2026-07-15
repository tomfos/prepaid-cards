export function genererId(): string {
  return crypto.randomUUID();
}

/** Référence dossier lisible, ex. "KYC-2026-000482". */
export function genererReferenceDossier(sequence: number): string {
  const annee = new Date().getFullYear();
  return `KYC-${annee}-${String(sequence).padStart(6, "0")}`;
}

/** Référence transaction lisible, ex. "TRX-8F2C41". */
export function genererReferenceTransaction(): string {
  return `TRX-${crypto.randomUUID().slice(0, 6).toUpperCase()}`;
}

const DIACRITICS_REGEX = new RegExp("[\\u0300-\\u036f]", "g");

export function genererAppId(raisonSociale: string): string {
  const base = raisonSociale
    .normalize("NFD")
    .replace(DIACRITICS_REGEX, "")
    .replace(/[^a-zA-Z0-9]/g, "")
    .toUpperCase()
    .slice(0, 8);
  return `${base || "PARTNER"}_${crypto.randomUUID().slice(0, 4).toUpperCase()}`;
}
