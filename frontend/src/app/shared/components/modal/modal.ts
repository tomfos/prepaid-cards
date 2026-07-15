import { Component, input, output } from "@angular/core";
import { AppIcon } from "../icon/icon";

@Component({
  selector: "app-modal",
  imports: [AppIcon],
  templateUrl: "./modal.html",
  styleUrl: "./modal.scss",
})
export class Modal {
  readonly ouvert = input.required<boolean>();
  readonly titre = input.required<string>();
  readonly largeur = input<"sm" | "md" | "lg">("md");
  readonly fermeture = output<void>();
}
