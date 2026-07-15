import { Injectable, signal } from "@angular/core";
import {
  Carte,
  Client,
  CommandeCartes,
  CredentialApi,
  DocumentKYC,
  DossierKYC,
  GabaritNotification,
  JournalAudit,
  Notification,
  Paiement,
  Partenaire,
  Transaction,
  UtilisateurInterne,
  UtilisateurPartenaire,
} from "../models";
import {
  CARTES_SEED,
  CLIENTS_SEED,
  COMMANDES_CARTES_SEED,
  CREDENTIALS_API_SEED,
  DOCUMENTS_SEED,
  DOSSIERS_KYC_SEED,
  GABARITS_NOTIFICATION_SEED,
  JOURNAL_AUDIT_SEED,
  NOTIFICATIONS_SEED,
  PAIEMENTS_SEED,
  PARTENAIRES_SEED,
  TRANSACTIONS_SEED,
  UTILISATEURS_INTERNES_SEED,
  UTILISATEURS_PARTENAIRE_SEED,
} from "./mock-data.seed";

/**
 * MockDbService — "base de données" en mémoire, réactive (signals).
 *
 * Cette classe est le SEUL point de couplage avec le caractère "mock" de
 * l'application : chaque collection est exposée comme un signal en lecture
 * seule, et modifiée uniquement via les méthodes des services de domaine
 * (PartenaireService, DossierKycService, ...). Le jour où le backend Spring
 * Boot sera disponible, ce service est remplacé par des appels HttpClient
 * (voir chaque service de domaine : la signature publique ne change pas,
 * seule l'implémentation interne bascule de signal-store vers HTTP + cache).
 */
@Injectable({ providedIn: "root" })
export class MockDbService {
  private readonly _partenaires = signal<Partenaire[]>(structuredClone(PARTENAIRES_SEED));
  private readonly _clients = signal<Client[]>(structuredClone(CLIENTS_SEED));
  private readonly _dossiers = signal<DossierKYC[]>(structuredClone(DOSSIERS_KYC_SEED));
  private readonly _documents = signal<DocumentKYC[]>(structuredClone(DOCUMENTS_SEED));
  private readonly _paiements = signal<Paiement[]>(structuredClone(PAIEMENTS_SEED));
  private readonly _cartes = signal<Carte[]>(structuredClone(CARTES_SEED));
  private readonly _transactions = signal<Transaction[]>(structuredClone(TRANSACTIONS_SEED));
  private readonly _credentials = signal<CredentialApi[]>(structuredClone(CREDENTIALS_API_SEED));
  private readonly _commandes = signal<CommandeCartes[]>(structuredClone(COMMANDES_CARTES_SEED));
  private readonly _notifications = signal<Notification[]>(structuredClone(NOTIFICATIONS_SEED));
  private readonly _gabarits = signal<GabaritNotification[]>(structuredClone(GABARITS_NOTIFICATION_SEED));
  private readonly _journalAudit = signal<JournalAudit[]>(structuredClone(JOURNAL_AUDIT_SEED));
  private readonly _utilisateursInternes = signal<UtilisateurInterne[]>(structuredClone(UTILISATEURS_INTERNES_SEED));
  private readonly _utilisateursPartenaire = signal<UtilisateurPartenaire[]>(structuredClone(UTILISATEURS_PARTENAIRE_SEED));

  readonly partenaires = this._partenaires.asReadonly();
  readonly clients = this._clients.asReadonly();
  readonly dossiers = this._dossiers.asReadonly();
  readonly documents = this._documents.asReadonly();
  readonly paiements = this._paiements.asReadonly();
  readonly cartes = this._cartes.asReadonly();
  readonly transactions = this._transactions.asReadonly();
  readonly credentials = this._credentials.asReadonly();
  readonly commandes = this._commandes.asReadonly();
  readonly notifications = this._notifications.asReadonly();
  readonly gabarits = this._gabarits.asReadonly();
  readonly journalAudit = this._journalAudit.asReadonly();
  readonly utilisateursInternes = this._utilisateursInternes.asReadonly();
  readonly utilisateursPartenaire = this._utilisateursPartenaire.asReadonly();

  // --- Mutateurs génériques (upsert / remove) -----------------------------
  setPartenaires(fn: (arr: Partenaire[]) => Partenaire[]) { this._partenaires.update(fn); }
  setClients(fn: (arr: Client[]) => Client[]) { this._clients.update(fn); }
  setDossiers(fn: (arr: DossierKYC[]) => DossierKYC[]) { this._dossiers.update(fn); }
  setDocuments(fn: (arr: DocumentKYC[]) => DocumentKYC[]) { this._documents.update(fn); }
  setPaiements(fn: (arr: Paiement[]) => Paiement[]) { this._paiements.update(fn); }
  setCartes(fn: (arr: Carte[]) => Carte[]) { this._cartes.update(fn); }
  setTransactions(fn: (arr: Transaction[]) => Transaction[]) { this._transactions.update(fn); }
  setCredentials(fn: (arr: CredentialApi[]) => CredentialApi[]) { this._credentials.update(fn); }
  setCommandes(fn: (arr: CommandeCartes[]) => CommandeCartes[]) { this._commandes.update(fn); }
  setNotifications(fn: (arr: Notification[]) => Notification[]) { this._notifications.update(fn); }
  setGabarits(fn: (arr: GabaritNotification[]) => GabaritNotification[]) { this._gabarits.update(fn); }
  setJournalAudit(fn: (arr: JournalAudit[]) => JournalAudit[]) { this._journalAudit.update(fn); }
  setUtilisateursInternes(fn: (arr: UtilisateurInterne[]) => UtilisateurInterne[]) { this._utilisateursInternes.update(fn); }
  setUtilisateursPartenaire(fn: (arr: UtilisateurPartenaire[]) => UtilisateurPartenaire[]) { this._utilisateursPartenaire.update(fn); }
}
