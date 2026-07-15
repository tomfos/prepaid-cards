/**
 * ACTEUR («abstract» dans le diagramme de classes métier) : racine commune à
 * CLIENT, PARTENAIRE et UTILISATEUR_INTERNE. En TypeScript on modélise
 * l'héritage par extension d'interface plutôt que par classe abstraite.
 */
export interface Acteur {
  id: string;
  nom: string;
}

export type RoleInterne =
  | "admin"
  | "gestionnaire"
  | "agent"
  | "comptable"
  | "lecture_seule";

export const LIBELLES_ROLE_INTERNE: Record<RoleInterne, string> = {
  admin: "Administrateur banque",
  gestionnaire: "Gestionnaire",
  agent: "Agent activateur",
  comptable: "Comptable",
  lecture_seule: "Lecture seule (audit / conformité)",
};

/** UTILISATEUR_INTERNE — employé Afriland authentifié via Active Directory. */
export interface UtilisateurInterne extends Acteur {
  identifiantAD: string;
  email: string;
  role: RoleInterne;
  actif: boolean;
  agenceOuDirection?: string;
  dateCreation: string;
  dernierAcces?: string;
}

/** CLIENT — souscripteur d'une carte prépayée. */
export interface Client extends Acteur {
  prenom: string;
  numeroCNI: string;
  telephone: string;
  email: string;
  dateCreation: string;
}
