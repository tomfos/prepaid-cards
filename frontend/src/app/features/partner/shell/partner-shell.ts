import { Component, computed, inject } from "@angular/core";
import { Router } from "@angular/router";
import { AuthService } from "../../../core/services";
import { AppShell, SectionNav } from "../../../shared/components";

@Component({
  selector: "app-partner-shell",
  imports: [AppShell],
  template: `
    <app-shell
      sousMarque="Portail Partenaire"
      [sections]="sections()"
      [fil]="['Partenaire']"
      [badgeContexte]="partenaireNom()"
      [nomUtilisateur]="nomAffiche()"
      [roleUtilisateur]="role()"
      (deconnexion)="seDeconnecter()"
    />
  `,
})
export class PartnerShell {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly nomAffiche = computed(() => this.auth.session()?.nomAffiche ?? "");
  readonly partenaireNom = computed(() => this.auth.session()?.partenaireNom ?? "");
  readonly role = computed(() => (this.auth.session()?.profil === "partenaire_admin" ? "Administrateur partenaire" : "Opérateur"));

  readonly sections = computed<SectionNav[]>(() => [
    {
      items: [{ label: "Tableau de bord", route: "/partenaire/tableau-de-bord", icone: "home" }],
    },
    {
      titre: "Vente",
      items: [
        { label: "Mes dossiers KYC", route: "/partenaire/dossiers-kyc", icone: "file-text" },
        { label: "Commandes de cartes", route: "/partenaire/commandes", icone: "layers" },
        { label: "Transactions", route: "/partenaire/transactions", icone: "activity" },
      ],
    },
    {
      titre: "Espace",
      items: [
        { label: "Tokens API", route: "/partenaire/tokens", icone: "key" },
        { label: "Utilisateurs", route: "/partenaire/utilisateurs", icone: "users" },
        { label: "Paramètres", route: "/partenaire/parametres", icone: "settings" },
      ],
    },
  ]);

  seDeconnecter(): void {
    this.auth.logout();
    this.router.navigateByUrl("/connexion");
  }
}
