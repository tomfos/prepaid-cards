export type StatutCredential = "actif" | "expire" | "revoque";

export const LIBELLES_STATUT_CREDENTIAL: Record<StatutCredential, string> = {
  actif: "Actif",
  expire: "Expiré",
  revoque: "Révoqué",
};

/**
 * CREDENTIAL_API — identifiants de connexion à la gateway pour un partenaire
 * (App ID, secret, token). Le secret n'est jamais réaffiché en clair après sa
 * génération initiale (EF-TOK-02) : seul `secretApercu` (derniers caractères)
 * est conservé côté frontend pour affichage masqué.
 */
export interface CredentialApi {
  id: string;
  partenaireId: string;
  appId: string;
  secretApercu: string; // ex. "sk_live_••••••••ab12"
  tokenApercu: string;
  dateEmission: string;
  dateExpiration: string;
  dateRevocation?: string;
  statut: StatutCredential;
  derniereUtilisation?: string;
  environnement: "production" | "test";
}
