import { Acteur } from "./acteur.model";

/** PARTENAIRE_EXTERNE (EMF, FinTech) vs PARTENAIRE_INTERNE (Agence, Banque). */
export type TypePartenaire = "EMF" | "FinTech" | "Agence" | "Banque";

export const LIBELLES_TYPE_PARTENAIRE: Record<TypePartenaire, string> = {
  EMF: "Établissement de Microfinance",
  FinTech: "FinTech",
  Agence: "Agence Afriland",
  Banque: "Direction Afriland First Bank",
};

export type CategoriePartenaire = "externe" | "interne";

export function categoriePartenaire(type: TypePartenaire): CategoriePartenaire {
  return type === "EMF" || type === "FinTech" ? "externe" : "interne";
}

export type StatutPartenaire = "actif" | "suspendu" | "supprime";

export type ModeIntegration = "api" | "cle_en_main";

export interface ContactPartenaire {
  nomContact: string;
  emailContact: string;
  telephoneContact: string;
}

/** PARTENAIRE («abstract») — FinTech, EMF, agence ou direction interne. */
export interface Partenaire extends Acteur {
  raisonSociale: string;
  type: TypePartenaire;
  categorie: CategoriePartenaire;
  contact: ContactPartenaire;
  statut: StatutPartenaire;
  dateOnboarding: string;
  modeIntegration: ModeIntegration;
  lienPlateforme?: string;
  logoUrl?: string;
  couleurMarque?: string;
  /** Rattachement au cloisonnement : index utilisé pour filtrer les dossiers/transactions du partenaire. */
  codePartenaire: string;
}

export type RolePartenaire = "partenaire_admin" | "partenaire_operateur";

export const LIBELLES_ROLE_PARTENAIRE: Record<RolePartenaire, string> = {
  partenaire_admin: "Administrateur partenaire",
  partenaire_operateur: "Opérateur (vente au quotidien)",
};

/** Utilisateur au sein de l'espace d'un partenaire (§8 profils partenaires). */
export interface UtilisateurPartenaire {
  id: string;
  partenaireId: string;
  nom: string;
  email: string;
  role: RolePartenaire;
  actif: boolean;
  dateInvitation: string;
  dernierAcces?: string;
}

export type StatutCommande = "en_cours" | "livree" | "annulee";

/** COMMANDE_CARTES — lot de cartes commandé par un partenaire. */
export interface CommandeCartes {
  id: string;
  partenaireId: string;
  quantite: number;
  dateCommande: string;
  statut: StatutCommande;
  quantiteVendue: number;
  quantiteActivee: number;
}
