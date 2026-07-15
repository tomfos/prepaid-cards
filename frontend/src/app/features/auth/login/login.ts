import { Component, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { Router, RouterLink } from "@angular/router";
import { AuthService } from "../../../core/services";
import { AppIcon, FieldHelp, ToastService } from "../../../shared/components";

type OngletConnexion = "employe" | "partenaire";

@Component({
  selector: "app-login",
  imports: [FormsModule, RouterLink, AppIcon, FieldHelp],
  templateUrl: "./login.html",
  styleUrl: "./login.scss",
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  readonly onglet = signal<OngletConnexion>("employe");
  readonly enCours = signal(false);
  readonly erreur = signal<string | null>(null);

  identifiantAD = "";
  motDePasseEmploye = "";

  emailPartenaire = "";
  motDePassePartenaire = "";

  choisirOnglet(o: OngletConnexion): void {
    this.onglet.set(o);
    this.erreur.set(null);
  }

  connexionEmploye(): void {
    if (!this.identifiantAD.trim()) return;
    this.enCours.set(true);
    this.erreur.set(null);
    this.auth.loginEmploye(this.identifiantAD, this.motDePasseEmploye).subscribe({
      next: (session) => {
        this.enCours.set(false);
        this.toast.succes(`Bienvenue ${session.nomAffiche.replace(/\b\w/g, (c) => c.toUpperCase())}.`);
        this.router.navigateByUrl("/banque/tableau-de-bord");
      },
      error: (err: Error) => {
        this.enCours.set(false);
        this.erreur.set(err.message);
      },
    });
  }

  connexionPartenaire(): void {
    if (!this.emailPartenaire.trim()) return;
    this.enCours.set(true);
    this.erreur.set(null);
    this.auth.loginPartenaire(this.emailPartenaire, this.motDePassePartenaire).subscribe({
      next: (session) => {
        this.enCours.set(false);
        this.toast.succes(`Bienvenue, ${session.partenaireNom}.`);
        this.router.navigateByUrl("/partenaire/tableau-de-bord");
      },
      error: (err: Error) => {
        this.enCours.set(false);
        this.erreur.set(err.message);
      },
    });
  }

  remplirDemoEmploye(identifiant: string): void {
    this.identifiantAD = identifiant;
    this.motDePasseEmploye = "demo";
  }

  remplirDemoPartenaire(email: string): void {
    this.emailPartenaire = email;
    this.motDePassePartenaire = "demo";
  }
}
