import { DecimalPipe } from "@angular/common";
import { Component, computed, input } from "@angular/core";
import { ToneBadge } from "../../../core/utils";

export interface SegmentDonut {
  label: string;
  valeur: number;
  tone: ToneBadge;
}

const COULEUR_PAR_TONE: Record<ToneBadge, string> = {
  primary: "var(--color-primary)",
  success: "var(--chart-good)",
  warning: "var(--chart-warning)",
  critical: "var(--chart-critical)",
  serious: "var(--chart-serious)",
  neutral: "var(--color-line-strong)",
};

interface SegmentCalcule extends SegmentDonut {
  pourcentage: number;
  dashoffset: number;
  couleur: string;
}

/** Donut simple (répartition par statut) — légende toujours visible, jamais de couleur seule pour porter le sens. */
@Component({
  selector: "app-donut-chart",
  imports: [DecimalPipe],
  templateUrl: "./donut-chart.html",
  styleUrl: "./donut-chart.scss",
})
export class DonutChart {
  readonly donnees = input.required<SegmentDonut[]>();
  readonly libelleCentre = input<string>("Total");

  private readonly circonference = 2 * Math.PI * 40;

  readonly total = computed(() => this.donnees().reduce((s, d) => s + d.valeur, 0));

  readonly segments = computed<SegmentCalcule[]>(() => {
    const total = this.total() || 1;
    let cumul = 0;
    return this.donnees().map((d) => {
      const pourcentage = (d.valeur / total) * 100;
      const segment: SegmentCalcule = {
        ...d,
        pourcentage,
        dashoffset: -((cumul / 100) * this.circonference),
        couleur: COULEUR_PAR_TONE[d.tone],
      };
      cumul += pourcentage;
      return segment;
    });
  });

  longueurArc(pourcentage: number): string {
    const longueur = (pourcentage / 100) * this.circonference;
    return `${Math.max(0, longueur - 2)} ${this.circonference}`;
  }
}
