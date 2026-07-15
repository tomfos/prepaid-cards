import { DecimalPipe } from "@angular/common";
import { Component, computed, input } from "@angular/core";

@Component({
  selector: "app-kpi-progress",
  imports: [DecimalPipe],
  templateUrl: "./kpi-progress.html",
  styleUrl: "./kpi-progress.scss",
})
export class KpiProgress {
  readonly valeur = input.required<number>();
  readonly objectif = input.required<number>();
  readonly libelle = input<string>("Progression");

  readonly pourcentage = computed(() => Math.min(100, (this.valeur() / this.objectif()) * 100));
}
