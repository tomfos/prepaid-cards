import { Component, input } from "@angular/core";
import { AppIcon } from "../icon/icon";

export type AccentStatCard = "primary" | "success" | "warning" | "critical" | "neutral" | "violet";

@Component({
  selector: "app-stat-card",
  imports: [AppIcon],
  templateUrl: "./stat-card.html",
  styleUrl: "./stat-card.scss",
})
export class StatCard {
  readonly icone = input<string>("chart");
  readonly libelle = input.required<string>();
  readonly valeur = input.required<string | number | null>();
  readonly sousLigne = input<string>("");
  readonly accent = input<AccentStatCard>("primary");

  /** Évolution vs période précédente, ex. 12.5 ou -4.2 — affichée avec une flèche colorée. */
  readonly tendance = input<number | null>(null);
  /** Si false, une évolution négative est présentée en positif (ex. "en attente" qui baisse est une bonne nouvelle). */
  readonly hausseEstPositive = input<boolean>(true);
}
