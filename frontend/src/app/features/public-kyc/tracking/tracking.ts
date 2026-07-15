import { Component, computed, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { RouterLink } from "@angular/router";
import { CarteService, DossierKycService } from "../../../core/services";
import { LIBELLES_STATUT_DOSSIER, StatutDossierKYC, panMasque } from "../../../core/models";
import { AppIcon } from "../../../shared/components";
import { badgeDossier, formaterDateHeure } from "../../../core/utils";

const ETAPES: StatutDossierKYC[] = ["soumis", "paye", "active"];

@Component({
  selector: "app-tracking",
  imports: [FormsModule, RouterLink, AppIcon],
  templateUrl: "./tracking.html",
  styleUrl: "./tracking.scss",
})
export class Tracking {
  private readonly dossierKyc = inject(DossierKycService);
  private readonly carteService = inject(CarteService);

  readonly reference = signal("");
  readonly recherchee = signal("");
  readonly ETAPES = ETAPES;

  readonly dossier = computed(() => (this.recherchee() ? this.dossierKyc.parReference(this.recherchee())() : undefined));
  readonly client = computed(() => {
    const d = this.dossier();
    return d ? this.dossierKyc.clientDe(d) : undefined;
  });
  readonly carte = computed(() => {
    const d = this.dossier();
    return d ? this.carteService.parDossier(d.id)() : undefined;
  });

  rechercher(): void {
    this.recherchee.set(this.reference().trim());
  }

  libelle(statut: StatutDossierKYC): string {
    return LIBELLES_STATUT_DOSSIER[statut];
  }

  badge(statut: StatutDossierKYC) {
    return badgeDossier(statut);
  }

  formaterDate(iso: string): string {
    return formaterDateHeure(iso);
  }

  panAffiche(): string {
    const c = this.carte();
    return c ? panMasque(c) : "";
  }

  indexEtape(): number {
    const d = this.dossier();
    if (!d || d.statut === "rejete") return -1;
    return ETAPES.indexOf(d.statut);
  }
}
