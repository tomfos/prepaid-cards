import { DecimalPipe } from "@angular/common";
import { Component, computed, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { ActivatedRoute, RouterLink } from "@angular/router";
import { DossierKycService, PaiementService } from "../../../core/services";
import { MoyenPaiement } from "../../../core/models";
import { AppIcon, FieldHelp, FileCapture } from "../../../shared/components";

const MONTANT_CARTE_PREPAYEE = 5000;

@Component({
  selector: "app-payment",
  imports: [FormsModule, RouterLink, DecimalPipe, AppIcon, FieldHelp, FileCapture],
  templateUrl: "./payment.html",
  styleUrl: "./payment.scss",
})
export class Payment {
  private readonly route = inject(ActivatedRoute);
  private readonly dossierKyc = inject(DossierKycService);
  private readonly paiementService = inject(PaiementService);

  readonly montant = MONTANT_CARTE_PREPAYEE;
  readonly dossierId = this.route.snapshot.paramMap.get("dossierId") ?? "";
  readonly dossier = this.dossierKyc.parId(this.dossierId);

  readonly moyenChoisi = signal<MoyenPaiement | null>(null);
  readonly recuSara = signal<string | null>(null);
  readonly referenceRecu = signal("");
  readonly enCours = signal(false);
  readonly termine = signal(false);

  readonly compteSara = "AFB-SARA-000482";

  readonly peutValiderSara = computed(() => !!this.recuSara() && this.referenceRecu().trim().length > 2);

  choisir(moyen: MoyenPaiement): void {
    this.moyenChoisi.set(moyen);
  }

  payerOMouMoMo(): void {
    const moyen = this.moyenChoisi();
    if (!moyen || moyen === "SARA") return;
    this.enCours.set(true);
    this.paiementService.soumettre({ dossierId: this.dossierId, montant: this.montant, moyen }).subscribe(() => {
      this.enCours.set(false);
      this.termine.set(true);
    });
  }

  soumettreSara(): void {
    if (!this.peutValiderSara()) return;
    this.enCours.set(true);
    this.paiementService
      .soumettre({ dossierId: this.dossierId, montant: this.montant, moyen: "SARA", referenceRecu: this.referenceRecu() })
      .subscribe(() => {
        this.enCours.set(false);
        this.termine.set(true);
      });
  }
}
