import { Component } from "@angular/core";
import { RouterLink } from "@angular/router";
import { AppIcon } from "../../../shared/components";

@Component({
  selector: "app-acces-refuse",
  imports: [RouterLink, AppIcon],
  template: `
    <div class="acces-refuse">
      <div class="acces-refuse__icon"><app-icon nom="ban" [taille]="28" /></div>
      <h1 class="text-xl">Accès non autorisé</h1>
      <p class="text-secondary" style="max-width: 40ch; text-align:center;">
        Votre profil ne dispose pas des droits nécessaires pour consulter cette page. Si vous pensez qu'il s'agit d'une erreur, contactez votre administrateur.
      </p>
      <a routerLink="/connexion" class="btn btn-primary">Retour à la connexion</a>
    </div>
  `,
  styles: [
    `
      .acces-refuse {
        min-height: 100vh;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        gap: var(--space-4);
        padding: var(--space-6);
        text-align: center;
      }
      .acces-refuse__icon {
        width: 4rem;
        height: 4rem;
        border-radius: 50%;
        background: var(--color-critical-tint);
        color: var(--color-critical);
        display: flex;
        align-items: center;
        justify-content: center;
      }
    `,
  ],
})
export class AccesRefuse {}
