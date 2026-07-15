import { Injectable, computed, inject } from "@angular/core";
import { Observable } from "rxjs";
import { tap } from "rxjs/operators";
import { MockDbService } from "./mock-db.service";
import { JournalAuditService } from "./journal-audit.service";
import {
  ContactPartenaire,
  ModeIntegration,
  Partenaire,
  TypePartenaire,
  UtilisateurPartenaire,
  categoriePartenaire,
} from "../models";
import { genererAppId, genererId, isoMaintenant, simulerAppel } from "../utils";
import { CredentialApiService } from "./credential-api.service";

export interface CreationPartenaireInput {
  raisonSociale: string;
  type: TypePartenaire;
  contact: ContactPartenaire;
  modeIntegration: ModeIntegration;
  codePartenaire: string;
}

/** Onboarding et cycle de vie des partenaires (EF-PRT). */
@Injectable({ providedIn: "root" })
export class PartenaireService {
  private readonly db = inject(MockDbService);
  private readonly audit = inject(JournalAuditService);
  private readonly credentials = inject(CredentialApiService);

  readonly partenaires = this.db.partenaires;

  readonly externes = computed(() => this.partenaires().filter((p) => p.categorie === "externe"));
  readonly internes = computed(() => this.partenaires().filter((p) => p.categorie === "interne"));
  readonly actifs = computed(() => this.partenaires().filter((p) => p.statut === "actif"));

  parId(id: string) {
    return computed(() => this.partenaires().find((p) => p.id === id));
  }

  utilisateursDe(partenaireId: string) {
    return computed(() => this.db.utilisateursPartenaire().filter((u) => u.partenaireId === partenaireId));
  }

  /** EF-PRT-02 : à la création, génère automatiquement les identifiants API et "envoie" l'email. */
  creer(input: CreationPartenaireInput): Observable<Partenaire> {
    const partenaire: Partenaire = {
      id: genererId(),
      nom: input.raisonSociale.split(" ").slice(0, 3).join(" "),
      raisonSociale: input.raisonSociale,
      type: input.type,
      categorie: categoriePartenaire(input.type),
      contact: input.contact,
      statut: "actif",
      dateOnboarding: isoMaintenant(),
      modeIntegration: input.modeIntegration,
      codePartenaire: input.codePartenaire.toUpperCase().replace(/\s+/g, "_"),
      lienPlateforme: input.modeIntegration === "cle_en_main" ? `esign.afbdei.com/${input.codePartenaire.toUpperCase()}` : undefined,
    };

    return simulerAppel(partenaire, 600).pipe(
      tap((p) => {
        this.db.setPartenaires((arr) => [p, ...arr]);
        const utilisateurAdmin: UtilisateurPartenaire = {
          id: genererId(),
          partenaireId: p.id,
          nom: input.contact.nomContact,
          email: input.contact.emailContact,
          role: "partenaire_admin",
          actif: true,
          dateInvitation: isoMaintenant(),
        };
        this.db.setUtilisateursPartenaire((arr) => [utilisateurAdmin, ...arr]);
        this.credentials.genererPour(p.id).subscribe();
        this.audit.enregistrer(
          "Création de partenaire",
          "PARTENAIRE",
          `Partenaire "${p.raisonSociale}" créé (${p.type}). Identifiants API générés, email envoyé à ${input.contact.emailContact}.`,
          p.id,
        );
      }),
    );
  }

  suspendre(partenaireId: string, motif: string): Observable<void> {
    return simulerAppel(undefined, 400).pipe(
      tap(() => {
        this.db.setPartenaires((arr) => arr.map((p) => (p.id === partenaireId ? { ...p, statut: "suspendu" } : p)));
        this.audit.enregistrer("Suspension de partenaire", "PARTENAIRE", `Accès suspendu. Motif : ${motif}`, partenaireId);
      }),
    );
  }

  reactiver(partenaireId: string): Observable<void> {
    return simulerAppel(undefined, 400).pipe(
      tap(() => {
        this.db.setPartenaires((arr) => arr.map((p) => (p.id === partenaireId ? { ...p, statut: "actif" } : p)));
        this.audit.enregistrer("Réactivation de partenaire", "PARTENAIRE", "Accès réactivé.", partenaireId);
      }),
    );
  }

  supprimer(partenaireId: string): Observable<void> {
    return simulerAppel(undefined, 500).pipe(
      tap(() => {
        this.db.setPartenaires((arr) => arr.map((p) => (p.id === partenaireId ? { ...p, statut: "supprime" } : p)));
        this.credentials.revoquerToutPour(partenaireId);
        this.audit.enregistrer(
          "Suppression de partenaire",
          "PARTENAIRE",
          "Partenaire supprimé. Tous les tokens révoqués. Les données KYC déjà collectées restent conservées dans le NAS.",
          partenaireId,
        );
      }),
    );
  }

  inviterUtilisateur(partenaireId: string, nom: string, email: string, role: "partenaire_admin" | "partenaire_operateur"): Observable<void> {
    const utilisateur: UtilisateurPartenaire = {
      id: genererId(),
      partenaireId,
      nom,
      email,
      role,
      actif: true,
      dateInvitation: isoMaintenant(),
    };
    return simulerAppel(undefined, 400).pipe(
      tap(() => {
        this.db.setUtilisateursPartenaire((arr) => [utilisateur, ...arr]);
        this.audit.enregistrer("Invitation d'un utilisateur partenaire", "UTILISATEUR_PARTENAIRE", `${email} invité avec le rôle ${role}.`, partenaireId);
      }),
    );
  }
}
