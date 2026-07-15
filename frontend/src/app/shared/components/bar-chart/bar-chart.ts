import { Component, computed, input, signal } from "@angular/core";

export interface PointBarChart {
  label: string;
  valeur: number;
}

/** Barres verticales — une seule série (montant encaissé par jour), trait fin, coins arrondis, infobulle au survol. */
@Component({
  selector: "app-bar-chart",
  templateUrl: "./bar-chart.html",
  styleUrl: "./bar-chart.scss",
})
export class BarChart {
  readonly donnees = input.required<PointBarChart[]>();
  readonly suffixe = input<string>("");

  readonly survole = signal<number | null>(null);

  readonly max = computed(() => Math.max(1, ...this.donnees().map((d) => d.valeur)));

  hauteurPct(valeur: number): number {
    return Math.max(2, (valeur / this.max()) * 100);
  }

  survolerIndex(i: number | null): void {
    this.survole.set(i);
  }

  formaterValeur(v: number): string {
    return new Intl.NumberFormat("fr-FR").format(v) + this.suffixe();
  }
}
