import { RoleInterne } from "./acteur.model";

/** Les 4 grandes familles de connexion supportées par la gateway. */
export type ProfilConnexion =
  | "utilisateur_interne"
  | "partenaire_admin"
  | "partenaire_operateur"
  | "client";

export type Permission =
  | "kyc.consulter_tout"
  | "kyc.consulter_partenaire"
  | "kyc.rejeter"
  | "partenaire.gerer"
  | "partenaire.consulter_activite"
  | "token.gerer"
  | "transaction.consulter_tout"
  | "transaction.consulter_partenaire"
  | "utilisateur.gerer"
  | "notification.gerer"
  | "parametre.gerer"
  | "audit.consulter"
  | "export.executer"
  | "commande.passer";

/** Session active, tous profils confondus (mock — sera un JWT décodé côté backend). */
export interface Session {
  profil: ProfilConnexion;
  acteurId: string;
  nomAffiche: string;
  emailOuIdentifiant: string;
  role?: RoleInterne;
  partenaireId?: string;
  partenaireNom?: string;
  permissions: Permission[];
  connecteLe: string;
}

export const PERMISSIONS_PAR_ROLE_INTERNE: Record<RoleInterne, Permission[]> = {
  admin: [
    "kyc.consulter_tout",
    "kyc.rejeter",
    "partenaire.gerer",
    "partenaire.consulter_activite",
    "token.gerer",
    "transaction.consulter_tout",
    "utilisateur.gerer",
    "notification.gerer",
    "parametre.gerer",
    "audit.consulter",
    "export.executer",
  ],
  gestionnaire: [
    "kyc.consulter_tout",
    "kyc.rejeter",
    "partenaire.consulter_activite",
    "transaction.consulter_tout",
    "export.executer",
    "notification.gerer",
  ],
  agent: ["kyc.consulter_tout"],
  comptable: ["transaction.consulter_tout", "export.executer"],
  lecture_seule: ["kyc.consulter_tout", "transaction.consulter_tout", "audit.consulter", "export.executer"],
};

export const PERMISSIONS_PARTENAIRE_ADMIN: Permission[] = [
  "kyc.consulter_partenaire",
  "transaction.consulter_partenaire",
  "commande.passer",
  "utilisateur.gerer",
  "token.gerer",
  "export.executer",
];

export const PERMISSIONS_PARTENAIRE_OPERATEUR: Permission[] = [
  "kyc.consulter_partenaire",
  "transaction.consulter_partenaire",
];
