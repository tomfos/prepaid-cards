import { DatePipe } from "@angular/common";
import { Component, computed, inject } from "@angular/core";
import { AuthService, CredentialApiService } from "../../../core/services";
import { badgeCredential, ilYA } from "../../../core/utils";
import { AppIcon, ConfirmDialogService, PageHeader, StatusBadge, ToastService } from "../../../shared/components";

@Component({
  selector: "app-partner-tokens",
  imports: [DatePipe, AppIcon, PageHeader, StatusBadge],
  templateUrl: "./partner-tokens.html",
  styleUrl: "./partner-tokens.scss",
})
export class PartnerTokens {
  private readonly auth = inject(AuthService);
  private readonly credentialService = inject(CredentialApiService);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);

  readonly partenaireId = computed(() => this.auth.session()?.partenaireId ?? "");
  readonly credentials = computed(() => this.credentialService.parPartenaire(this.partenaireId())());

  readonly badgeCredential = badgeCredential;
  readonly ilYA = ilYA;

  async demanderRotation(id: string): Promise<void> {
    const ok = await this.confirmDialog.demander({
      titre: "Demander une rotation du token",
      message: "Un nouveau secret sera généré immédiatement. Mettez à jour votre intégration dès réception du nouveau secret par email.",
      libelleConfirmer: "Confirmer la demande",
    });
    if (!ok) return;
    this.credentialService.faireRotation(id).subscribe(() => this.toast.succes("Nouveau secret généré et envoyé par email."));
  }
}
