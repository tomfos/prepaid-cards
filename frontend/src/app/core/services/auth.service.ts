import { Injectable, computed, inject, signal } from "@angular/core";
import { Observable, throwError } from "rxjs";
import { map } from "rxjs/operators";
import { MockDbService } from "./mock-db.service";
import {
  PERMISSIONS_PAR_ROLE_INTERNE,
  PERMISSIONS_PARTENAIRE_ADMIN,
  PERMISSIONS_PARTENAIRE_OPERATEUR,
  Permission,
  Session,
} from "../models";
import { isoMaintenant, simulerAppel } from "../utils";

const CLE_SESSION = "acp_session_v1";
const DUREE_INACTIVITE_MS = 25 * 60 * 1000; // EF-ADM / §12.1 — expiration automatique des sessions inactives

/**
 * Authentification mock, en attendant le raccordement réel :
 * - Employés Afriland  -> Active Directory / SSO (EF-ADM-01)
 * - Partenaires        -> compte de l'espace partenaire (App ID côté API à part, EF-TOK)
 *
 * Toute la logique de vérification de mot de passe est ici volontairement
 * absente : un futur backend Spring Boot exposera `/auth/login` et renverra
 * un JWT ; ce service n'aura alors qu'à stocker le token et décoder les
 * permissions, sans changer la signature de `session()` ni des guards.
 */
@Injectable({ providedIn: "root" })
export class AuthService {
  private readonly db = inject(MockDbService);
  private readonly _session = signal<Session | null>(this.lireSessionStockee());
  private minuteurInactivite?: ReturnType<typeof setTimeout>;

  readonly session = this._session.asReadonly();
  readonly estConnecte = computed(() => this._session() !== null);

  constructor() {
    this.reprogrammerExpiration();
  }

  loginEmploye(identifiantAD: string, _motDePasse: string): Observable<Session> {
    const idNorm = identifiantAD.trim().toLowerCase();
    const utilisateur = this.db
      .utilisateursInternes()
      .find((u) => u.identifiantAD.toLowerCase() === idNorm || u.email.toLowerCase() === idNorm);

    if (!utilisateur) {
      return throwError(() => new Error("Identifiant Active Directory introuvable."));
    }
    if (!utilisateur.actif) {
      return throwError(() => new Error("Ce compte employé a été désactivé."));
    }

    const session: Session = {
      profil: "utilisateur_interne",
      acteurId: utilisateur.id,
      nomAffiche: utilisateur.identifiantAD.replace(".", " "),
      emailOuIdentifiant: utilisateur.identifiantAD,
      role: utilisateur.role,
      permissions: PERMISSIONS_PAR_ROLE_INTERNE[utilisateur.role],
      connecteLe: isoMaintenant(),
    };
    return simulerAppel(session, 500).pipe(map((s) => this.ouvrirSession(s)));
  }

  loginPartenaire(email: string, _motDePasse: string): Observable<Session> {
    const emailNorm = email.trim().toLowerCase();
    const utilisateur = this.db.utilisateursPartenaire().find((u) => u.email.toLowerCase() === emailNorm);

    if (!utilisateur) {
      return throwError(() => new Error("Aucun compte partenaire associé à cet email."));
    }
    const partenaire = this.db.partenaires().find((p) => p.id === utilisateur.partenaireId);
    if (!partenaire) {
      return throwError(() => new Error("Partenaire introuvable."));
    }
    if (partenaire.statut === "suspendu") {
      return throwError(() => new Error("L'accès de votre entreprise a été suspendu par Afriland First Bank."));
    }
    if (partenaire.statut === "supprime" || !utilisateur.actif) {
      return throwError(() => new Error("Ce compte n'est plus actif."));
    }

    const session: Session = {
      profil: utilisateur.role === "partenaire_admin" ? "partenaire_admin" : "partenaire_operateur",
      acteurId: utilisateur.id,
      nomAffiche: utilisateur.nom,
      emailOuIdentifiant: utilisateur.email,
      partenaireId: partenaire.id,
      partenaireNom: partenaire.nom,
      permissions: utilisateur.role === "partenaire_admin" ? PERMISSIONS_PARTENAIRE_ADMIN : PERMISSIONS_PARTENAIRE_OPERATEUR,
      connecteLe: isoMaintenant(),
    };
    return simulerAppel(session, 500).pipe(map((s) => this.ouvrirSession(s)));
  }

  logout(): void {
    this._session.set(null);
    sessionStorage.removeItem(CLE_SESSION);
    if (this.minuteurInactivite) clearTimeout(this.minuteurInactivite);
  }

  aLaPermission(permission: Permission): boolean {
    return this._session()?.permissions.includes(permission) ?? false;
  }

  signalerActivite(): void {
    this.reprogrammerExpiration();
  }

  private ouvrirSession(session: Session): Session {
    this._session.set(session);
    sessionStorage.setItem(CLE_SESSION, JSON.stringify(session));
    this.reprogrammerExpiration();
    return session;
  }

  private reprogrammerExpiration(): void {
    if (this.minuteurInactivite) clearTimeout(this.minuteurInactivite);
    if (!this._session()) return;
    this.minuteurInactivite = setTimeout(() => this.logout(), DUREE_INACTIVITE_MS);
  }

  private lireSessionStockee(): Session | null {
    try {
      const brut = sessionStorage.getItem(CLE_SESSION);
      return brut ? (JSON.parse(brut) as Session) : null;
    } catch {
      return null;
    }
  }
}
