import { DatePipe } from "@angular/common";
import { Component, computed, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { AuthService, PartenaireService } from "../../../core/services";
import { LIBELLES_ROLE_PARTENAIRE, RolePartenaire } from "../../../core/models";
import { AppIcon, Avatar, FieldHelp, Modal, PageHeader, ToastService } from "../../../shared/components";

@Component({
  selector: "app-partner-users",
  imports: [FormsModule, DatePipe, AppIcon, Avatar, Modal, PageHeader, FieldHelp],
  templateUrl: "./partner-users.html",
  styleUrl: "./partner-users.scss",
})
export class PartnerUsers {
  private readonly auth = inject(AuthService);
  private readonly partenaireService = inject(PartenaireService);
  private readonly toast = inject(ToastService);

  readonly partenaireId = computed(() => this.auth.session()?.partenaireId ?? "");
  readonly utilisateurs = computed(() => this.partenaireService.utilisateursDe(this.partenaireId())());

  readonly LIBELLES_ROLE = LIBELLES_ROLE_PARTENAIRE;
  readonly modalOuverte = signal(false);
  readonly enCours = signal(false);

  nom = "";
  email = "";
  role: RolePartenaire = "partenaire_operateur";

  ouvrirModal(): void {
    this.nom = "";
    this.email = "";
    this.role = "partenaire_operateur";
    this.modalOuverte.set(true);
  }

  inviter(): void {
    if (!this.nom.trim() || !this.email.includes("@")) return;
    this.enCours.set(true);
    this.partenaireService.inviterUtilisateur(this.partenaireId(), this.nom, this.email, this.role).subscribe(() => {
      this.enCours.set(false);
      this.modalOuverte.set(false);
      this.toast.succes(`${this.nom} a été invité par email.`);
    });
  }
}
