import { Component, computed, inject } from "@angular/core";
import { Router } from "@angular/router";
import { AuthService, NotificationService } from "../../../core/services";
import { LIBELLES_ROLE_INTERNE } from "../../../core/models";
import { AppShell, SectionNav } from "../../../shared/components";

@Component({
  selector: "app-bank-shell",
  imports: [AppShell],
  template: `
    <app-shell
      sousMarque="Espace Banque"
      [sections]="sections()"
      [fil]="['Banque']"
      [nomUtilisateur]="nomAffiche()"
      [roleUtilisateur]="role()"
      (deconnexion)="seDeconnecter()"
    />
  `,
})
export class BankShell {
  private readonly auth = inject(AuthService);
  private readonly notifications = inject(NotificationService);
  private readonly router = inject(Router);

  readonly nomAffiche = computed(() => this.auth.session()?.nomAffiche ?? "");
  readonly role = computed(() => {
    const r = this.auth.session()?.role;
    return r ? LIBELLES_ROLE_INTERNE[r] : "";
  });

  readonly sections = computed<SectionNav[]>(() => [
    {
      titre: "Pilotage",
      items: [{ label: "Tableau de bord", route: "/banque/tableau-de-bord", icone: "home" }],
    },
    {
      titre: "Souscriptions",
      items: [{ label: "Dossiers KYC", route: "/banque/dossiers-kyc", icone: "file-text" }],
    },
    {
      titre: "Partenaires",
      items: [
        { label: "Partenaires", route: "/banque/partenaires", icone: "building" },
        { label: "Tokens & identifiants API", route: "/banque/tokens", icone: "key" },
        { label: "Transactions", route: "/banque/transactions", icone: "activity" },
      ],
    },
    {
      titre: "Organisation",
      items: [
        { label: "Notifications", route: "/banque/notifications", icone: "bell", badge: this.notifications.nonLues() || undefined },
        { label: "Utilisateurs & rôles", route: "/banque/utilisateurs", icone: "users" },
        { label: "Journal d'audit", route: "/banque/audit", icone: "shield" },
        { label: "Paramètres", route: "/banque/parametres", icone: "settings" },
      ],
    },
  ]);

  seDeconnecter(): void {
    this.auth.logout();
    this.router.navigateByUrl("/connexion");
  }
}
