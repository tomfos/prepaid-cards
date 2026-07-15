import { Component, computed, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { UtilisateurInterneService } from "../../../core/services";
import { LIBELLES_ROLE_INTERNE, RoleInterne } from "../../../core/models";
import { AppIcon, Avatar, FieldHelp, Modal, PageHeader, ToastService } from "../../../shared/components";

const ROLES: RoleInterne[] = ["admin", "gestionnaire", "agent", "comptable", "lecture_seule"];

@Component({
  selector: "app-users-roles",
  imports: [FormsModule, AppIcon, Avatar, Modal, PageHeader, FieldHelp],
  templateUrl: "./users-roles.html",
  styleUrl: "./users-roles.scss",
})
export class UsersRoles {
  private readonly utilisateurService = inject(UtilisateurInterneService);
  private readonly toast = inject(ToastService);

  readonly utilisateurs = computed(() => [...this.utilisateurService.utilisateurs()].sort((a, b) => a.nom.localeCompare(b.nom)));
  readonly LIBELLES_ROLE = LIBELLES_ROLE_INTERNE;
  readonly ROLES = ROLES;
  readonly modalOuverte = signal(false);

  identifiantAD = "";
  nom = "";
  email = "";
  role: RoleInterne = "agent";
  agenceOuDirection = "";

  ouvrirModal(): void {
    this.identifiantAD = "";
    this.nom = "";
    this.email = "";
    this.role = "agent";
    this.agenceOuDirection = "";
    this.modalOuverte.set(true);
  }

  changerRole(id: string, role: RoleInterne): void {
    this.utilisateurService.changerRole(id, role).subscribe(() => this.toast.succes("Rôle mis à jour."));
  }

  basculer(id: string): void {
    this.utilisateurService.basculerActivation(id).subscribe(() => this.toast.info("Statut du compte mis à jour."));
  }

  creer(): void {
    if (!this.identifiantAD.trim() || !this.nom.trim() || !this.email.includes("@")) return;
    this.utilisateurService.creer(this.identifiantAD, this.nom, this.email, this.role, this.agenceOuDirection).subscribe(() => {
      this.toast.succes("Utilisateur créé et rattaché à l'Active Directory.");
      this.modalOuverte.set(false);
    });
  }
}
