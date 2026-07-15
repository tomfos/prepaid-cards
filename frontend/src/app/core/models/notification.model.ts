export type CanalNotification = "email" | "sms" | "in_app";

export const LIBELLES_CANAL_NOTIFICATION: Record<CanalNotification, string> = {
  email: "Email",
  sms: "SMS",
  in_app: "Notification dans l'application",
};

export type StatutEnvoiNotification = "en_attente" | "envoyee" | "echouee";

export type EvenementNotification =
  | "dossier_soumis"
  | "dossier_rejete"
  | "paiement_recu"
  | "recu_sara_a_verifier"
  | "carte_activee"
  | "commande_traitee"
  | "token_expiration"
  | "token_revoque"
  | "partenaire_suspendu"
  | "echec_rapatriement"
  | "message_manuel";

export const LIBELLES_EVENEMENT: Record<EvenementNotification, string> = {
  dossier_soumis: "Dossier KYC soumis",
  dossier_rejete: "Dossier KYC rejeté",
  paiement_recu: "Paiement reçu",
  recu_sara_a_verifier: "Reçu SARA à vérifier",
  carte_activee: "Carte activée",
  commande_traitee: "Commande de cartes traitée",
  token_expiration: "Token proche de l'expiration",
  token_revoque: "Token révoqué",
  partenaire_suspendu: "Partenaire suspendu",
  echec_rapatriement: "Échec de rapatriement NAS",
  message_manuel: "Message envoyé manuellement",
};

export type DestinataireType = "client" | "partenaire" | "utilisateur_interne";

/** NOTIFICATION — centre de notifications multicanal (EF-NOT). */
export interface Notification {
  id: string;
  destinataireId: string;
  destinataireType: DestinataireType;
  destinataireNom: string;
  canal: CanalNotification;
  evenement: EvenementNotification;
  message: string;
  statutEnvoi: StatutEnvoiNotification;
  horodatage: string;
  lu: boolean;
}

/** Gabarit paramétrable par événement et par canal (EF-NOT-04). */
export interface GabaritNotification {
  id: string;
  evenement: EvenementNotification;
  canal: CanalNotification;
  sujet?: string;
  corps: string;
  actif: boolean;
}
