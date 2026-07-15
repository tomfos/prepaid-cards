import {
  LIBELLES_STATUT_CARTE,
  LIBELLES_STATUT_CREDENTIAL,
  LIBELLES_STATUT_DOSSIER,
  LIBELLES_STATUT_TRANSACTION,
  StatutCarte,
  StatutCredential,
  StatutDossierKYC,
  StatutEnvoiNotification,
  StatutPartenaire,
  StatutRapatriement,
  StatutTransaction,
} from "../models";
import { StatutCommande } from "../models/partenaire.model";

export type ToneBadge = "success" | "warning" | "critical" | "serious" | "neutral" | "primary";

export interface BadgeInfo {
  label: string;
  tone: ToneBadge;
}

export function badgeDossier(statut: StatutDossierKYC): BadgeInfo {
  const tone: Record<StatutDossierKYC, ToneBadge> = {
    soumis: "neutral",
    paye: "warning",
    active: "success",
    rejete: "critical",
  };
  return { label: LIBELLES_STATUT_DOSSIER[statut], tone: tone[statut] };
}

export function badgeTransaction(statut: StatutTransaction): BadgeInfo {
  const tone: Record<StatutTransaction, ToneBadge> = { succes: "success", en_attente: "warning", echec: "critical" };
  return { label: LIBELLES_STATUT_TRANSACTION[statut], tone: tone[statut] };
}

export function badgeCredential(statut: StatutCredential): BadgeInfo {
  const tone: Record<StatutCredential, ToneBadge> = { actif: "success", expire: "warning", revoque: "critical" };
  return { label: LIBELLES_STATUT_CREDENTIAL[statut], tone: tone[statut] };
}

export function badgePartenaire(statut: StatutPartenaire): BadgeInfo {
  const tone: Record<StatutPartenaire, ToneBadge> = { actif: "success", suspendu: "warning", supprime: "critical" };
  const label: Record<StatutPartenaire, string> = { actif: "Actif", suspendu: "Suspendu", supprime: "Supprimé" };
  return { label: label[statut], tone: tone[statut] };
}

export function badgeCommande(statut: StatutCommande): BadgeInfo {
  const tone: Record<StatutCommande, ToneBadge> = { en_cours: "warning", livree: "success", annulee: "critical" };
  const label: Record<StatutCommande, string> = { en_cours: "En cours", livree: "Livrée", annulee: "Annulée" };
  return { label: label[statut], tone: tone[statut] };
}

export function badgeCarte(statut: StatutCarte): BadgeInfo {
  const tone: Record<StatutCarte, ToneBadge> = { commandee: "neutral", activee: "success", bloquee: "critical" };
  return { label: LIBELLES_STATUT_CARTE[statut], tone: tone[statut] };
}

export function badgeNotification(statut: StatutEnvoiNotification): BadgeInfo {
  const tone: Record<StatutEnvoiNotification, ToneBadge> = { envoyee: "success", en_attente: "warning", echouee: "critical" };
  const label: Record<StatutEnvoiNotification, string> = { envoyee: "Envoyée", en_attente: "En attente", echouee: "Échouée" };
  return { label: label[statut], tone: tone[statut] };
}

export function badgeRapatriement(statut: StatutRapatriement): BadgeInfo {
  const tone: Record<StatutRapatriement, ToneBadge> = { en_attente: "neutral", rapatrie: "success", echec: "critical" };
  const label: Record<StatutRapatriement, string> = { en_attente: "En attente de rapatriement", rapatrie: "Rapatrié dans le NAS", echec: "Échec de rapatriement" };
  return { label: label[statut], tone: tone[statut] };
}
