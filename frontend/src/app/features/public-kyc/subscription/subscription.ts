import { Component, computed, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { ActivatedRoute, Router, RouterLink } from "@angular/router";
import { DossierKycService, PartenaireService } from "../../../core/services";
import { CanalOrigine, TypeDocument } from "../../../core/models";
import { AppIcon, FieldHelp, FileCapture, Stepper, ToastService } from "../../../shared/components";
import { EtapeStepper } from "../../../shared/components/stepper/stepper";

const ETAPES: EtapeStepper[] = [
  { titre: "Identité", sousTitre: "Vos informations" },
  { titre: "Documents", sousTitre: "Selfie & CNI" },
  { titre: "Récapitulatif", sousTitre: "Vérification" },
];

@Component({
  selector: "app-subscription",
  imports: [FormsModule, RouterLink, AppIcon, FieldHelp, FileCapture, Stepper],
  templateUrl: "./subscription.html",
  styleUrl: "./subscription.scss",
})
export class Subscription {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly dossierKyc = inject(DossierKycService);
  private readonly partenaireService = inject(PartenaireService);
  private readonly toast = inject(ToastService);

  readonly etapes = ETAPES;
  readonly etapeActive = signal(0);
  readonly envoiEnCours = signal(false);

  readonly codePartenaire = signal<string | null>(null);
  readonly partenaire = computed(() => {
    const code = this.codePartenaire();
    const tous = this.partenaireService.partenaires();
    return (code && tous.find((p) => p.codePartenaire === code)) || tous.find((p) => p.codePartenaire === "AFB_BANQUE");
  });

  // Étape 1 — Identité
  nom = "";
  prenom = "";
  numeroCNI = "";
  telephone = "";
  email = "";

  // Étape 2 — Documents
  selfie: string | null = null;
  cniRecto: string | null = null;
  cniVerso: string | null = null;

  constructor() {
    this.codePartenaire.set(this.route.snapshot.queryParamMap.get("partenaire"));
  }

  get etape1Valide(): boolean {
    return this.nom.trim().length > 1 && this.prenom.trim().length > 1 && this.numeroCNI.trim().length > 4 && this.telephone.trim().length > 6 && !!this.email.includes("@");
  }

  get etape2Valide(): boolean {
    return !!this.selfie && !!this.cniRecto && !!this.cniVerso;
  }

  suivant(): void {
    if (this.etapeActive() === 0 && !this.etape1Valide) return;
    if (this.etapeActive() === 1 && !this.etape2Valide) return;
    this.etapeActive.update((e) => Math.min(this.etapes.length - 1, e + 1));
  }

  precedent(): void {
    this.etapeActive.update((e) => Math.max(0, e - 1));
  }

  soumettre(): void {
    const partenaire = this.partenaire();
    if (!partenaire) return;
    this.envoiEnCours.set(true);

    const canal: CanalOrigine = partenaire.categorie === "interne" ? (partenaire.type === "Banque" ? "banque" : "agence") : (partenaire.type as CanalOrigine);
    const documents: Partial<Record<Extract<TypeDocument, "selfie" | "cni_recto" | "cni_verso">, string>> = {
      selfie: this.selfie ?? undefined,
      cni_recto: this.cniRecto ?? undefined,
      cni_verso: this.cniVerso ?? undefined,
    };

    this.dossierKyc
      .soumettre({
        nom: this.nom,
        prenom: this.prenom,
        numeroCNI: this.numeroCNI,
        telephone: this.telephone,
        email: this.email,
        partenaireId: partenaire.id,
        canalOrigine: canal,
        documentsCaptures: documents,
      })
      .subscribe((dossier) => {
        this.envoiEnCours.set(false);
        this.toast.succes(`Dossier ${dossier.reference} soumis avec succès.`);
        this.router.navigate(["/kyc/paiement", dossier.id]);
      });
  }
}
