import { Component } from "@angular/core";
import { AppIcon } from "../icon/icon";

/**
 * Description non technique sous chaque champ de formulaire (EF-KYC-03) :
 * explique à quoi sert l'information demandée, en lien avec les documents
 * exigés, dans un langage clair pour un utilisateur non technique.
 */
@Component({
  selector: "app-field-help",
  imports: [AppIcon],
  template: `
    <p class="field-help">
      <app-icon nom="alert-circle" [taille]="13" />
      <span><ng-content /></span>
    </p>
  `,
})
export class FieldHelp {}
