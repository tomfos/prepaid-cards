import { Component, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { Router } from "@angular/router";
import { PartenaireService } from "../../../core/services";
import { ModeIntegration, TypePartenaire } from "../../../core/models";
import { AppIcon, FieldHelp, PageHeader, ToastService } from "../../../shared/components";

@Component({
  selector: "app-partner-create",
  imports: [FormsModule, AppIcon, FieldHelp, PageHeader],
  templateUrl: "./partner-create.html",
  styleUrl: "./partner-create.scss",
})
export class PartnerCreate {
  private readonly partenaireService = inject(PartenaireService);
  private readonly toast = inject(ToastService);
  private readonly router = inject(Router);

  raisonSociale = "";
  type: TypePartenaire = "FinTech";
  codePartenaire = "";
  modeIntegration: ModeIntegration = "api";
  nomContact = "";
  emailContact = "";
  telephoneContact = "";

  readonly enCours = signal(false);

  get valide(): boolean {
    return (
      this.raisonSociale.trim().length > 2 &&
      this.codePartenaire.trim().length > 2 &&
      this.nomContact.trim().length > 1 &&
      this.emailContact.includes("@")
    );
  }

  creer(): void {
    if (!this.valide) return;
    this.enCours.set(true);
    this.partenaireService
      .creer({
        raisonSociale: this.raisonSociale,
        type: this.type,
        codePartenaire: this.codePartenaire,
        modeIntegration: this.modeIntegration,
        contact: {
          nomContact: this.nomContact,
          emailContact: this.emailContact,
          telephoneContact: this.telephoneContact,
        },
      })
      .subscribe((partenaire) => {
        this.enCours.set(false);
        this.toast.succes(`Partenaire "${partenaire.nom}" créé. Identifiants API générés et email envoyé à ${this.emailContact}.`);
        this.router.navigate(["/banque/partenaires", partenaire.id]);
      });
  }
}
