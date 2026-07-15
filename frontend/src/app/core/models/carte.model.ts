export type StatutCarte = "commandee" | "activee" | "bloquee";

export const LIBELLES_STATUT_CARTE: Record<StatutCarte, string> = {
  commandee: "Commandée",
  activee: "Activée",
  bloquee: "Bloquée",
};

/**
 * CARTE — règle de sécurité PAN (EF-CRT-03, alignée PCI DSS) : seuls les blocs
 * 1 et 4 (4 chiffres chacun) transitent vers le backend et sont persistés.
 * Les blocs 2 et 3 ne doivent JAMAIS exister côté serveur ni côté client
 * (aucune base, aucun journal, aucun localStorage/sessionStorage, aucun cache).
 * Ce modèle ne prévoit donc aucun champ pour ces blocs — leur absence est
 * structurelle, pas seulement une convention d'affichage.
 */
export interface Carte {
  id: string;
  panBloc1: string; // 4 chiffres
  panBloc4: string; // 4 chiffres
  statut: StatutCarte;
  dossierId?: string;
  commandeId?: string;
  /** Référence libre de l'agent AgentPortal ayant activé la carte — l'activation a lieu hors de cette plateforme (§7.1), ce n'est donc pas une relation vers UTILISATEUR_INTERNE. */
  referenceAgentExterne?: string;
  dateActivation?: string;
}

/** Représentation à l'écran, toujours masquée : "1234 **** **** 5678". */
export function panMasque(carte: Pick<Carte, "panBloc1" | "panBloc4">): string {
  return `${carte.panBloc1} **** **** ${carte.panBloc4}`;
}
