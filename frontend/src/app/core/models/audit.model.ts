/**
 * JOURNAL_AUDIT — traçabilité infalsifiable de toute action sensible
 * (EF-ADM-03, §12.3). Conservé au minimum 5 ans, exportable, consultable par
 * les profils habilités (lecture seule audit/conformité, administrateurs).
 */
export interface JournalAudit {
  id: string;
  acteurId: string;
  acteurNom: string;
  acteurRole: string;
  action: string;
  entiteConcernee: string;
  horodatage: string;
  detail: string;
  partenaireId?: string;
}

/** Métriques par service — identification du service le plus sollicité (ENF-SCA-02). */
export interface MetriqueService {
  service: string;
  appelsParMinute: number;
  tempsReponseMoyenMs: number;
  tauxErreurPct: number;
  volumeDonneesMoParHeure: number;
}
