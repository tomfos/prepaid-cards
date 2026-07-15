import { DatePipe, DecimalPipe } from "@angular/common";
import { Component, computed, inject, input, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { Router } from "@angular/router";
import {
  AuthService,
  CommandeCartesService,
  CredentialApiService,
  DossierKycService,
  JournalAuditService,
  NotificationService,
  PartenaireService,
  TransactionService,
} from "../../../core/services";
import { CanalNotification, LIBELLES_TYPE_PARTENAIRE } from "../../../core/models";
import { badgeCommande, badgeCredential, badgeDossier, badgePartenaire, badgeTransaction, formaterDateHeure, ilYA } from "../../../core/utils";
import { AppIcon, ConfirmDialogService, FieldHelp, Modal, PageHeader, StatCard, StatusBadge, ToastService } from "../../../shared/components";

@Component({
  selector: "app-partner-detail",
  imports: [DatePipe, DecimalPipe, FormsModule, AppIcon, PageHeader, StatCard, StatusBadge, Modal, FieldHelp],
  templateUrl: "./partner-detail.html",
  styleUrl: "./partner-detail.scss",
})
export class PartnerDetail {
  private readonly partenaireService = inject(PartenaireService);
  private readonly dossierKyc = inject(DossierKycService);
  private readonly transactionService = inject(TransactionService);
  private readonly commandeService = inject(CommandeCartesService);
  private readonly credentialService = inject(CredentialApiService);
  private readonly notificationService = inject(NotificationService);
  private readonly audit = inject(JournalAuditService);
  private readonly auth = inject(AuthService);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);
  private readonly router = inject(Router);

  readonly id = input<string>("");

  readonly partenaire = computed(() => this.partenaireService.parId(this.id())());
  readonly dossiers = computed(() => this.dossierKyc.parPartenaire(this.id())());
  readonly transactions = computed(() =>
    this.transactionService
      .filtrer({ partenaireId: this.id() })()
      .slice(0, 10),
  );
  readonly commandes = computed(() => this.commandeService.parPartenaire(this.id())());
  readonly credentials = computed(() => this.credentialService.parPartenaire(this.id())());
  readonly journal = computed(() => this.audit.parPartenaire(this.id())().slice(0, 8));

  readonly stockRestant = computed(() => this.commandeService.stockRestant(this.id())());
  readonly montantEncaisse = computed(() => this.transactions().filter((t) => t.statut === "succes").reduce((s, t) => s + t.montant, 0));
  /** Cartes vendues = dossiers dont le paiement est validé. L'activation a lieu dans AgentPortal, hors périmètre. */
  readonly cartesVendues = computed(() => this.dossiers().filter((d) => d.statut === "paye" || d.statut === "active").length);

  readonly peutGerer = computed(() => this.auth.aLaPermission("partenaire.gerer"));
  readonly LIBELLES_TYPE = LIBELLES_TYPE_PARTENAIRE;
  readonly badgePartenaire = badgePartenaire;
  readonly badgeDossier = badgeDossier;
  readonly badgeTransaction = badgeTransaction;
  readonly badgeCommande = badgeCommande;
  readonly badgeCredential = badgeCredential;
  readonly formaterDate = formaterDateHeure;
  readonly ilYA = ilYA;

  // ---- Envoi manuel d'une notification à ce partenaire (EF-NOT-01) ----------
  readonly modalNotifOuverte = signal(false);
  readonly envoiNotifEnCours = signal(false);
  canalNotif: CanalNotification = "email";
  messageNotif = "";

  ouvrirEnvoiNotification(): void {
    this.messageNotif = "";
    this.canalNotif = "email";
    this.modalNotifOuverte.set(true);
  }

  envoyerNotification(): void {
    const p = this.partenaire();
    if (!p || !this.messageNotif.trim()) return;
    this.envoiNotifEnCours.set(true);
    this.notificationService.envoyerManuelle("partenaire", p.id, p.nom, this.messageNotif.trim(), this.canalNotif).subscribe(() => {
      this.envoiNotifEnCours.set(false);
      this.modalNotifOuverte.set(false);
      this.toast.succes(`Notification envoyée à ${p.nom}.`);
    });
  }

  clientNom(dossierId: string): string {
    const d = this.dossiers().find((x) => x.id === dossierId);
    const c = d ? this.dossierKyc.clientDe(d) : undefined;
    return c ? `${c.prenom} ${c.nom}` : "—";
  }

  async suspendre(): Promise<void> {
    const p = this.partenaire();
    if (!p) return;
    const ok = await this.confirmDialog.demander({
      titre: `Suspendre ${p.nom}`,
      message: "Les accès API et à la plateforme seront immédiatement bloqués.",
      libelleConfirmer: "Suspendre",
      dangereux: true,
    });
    if (ok) this.partenaireService.suspendre(p.id, "Suspension manuelle").subscribe(() => this.toast.succes("Partenaire suspendu."));
  }

  reactiver(): void {
    const p = this.partenaire();
    if (!p) return;
    this.partenaireService.reactiver(p.id).subscribe(() => this.toast.succes("Partenaire réactivé."));
  }

  async supprimer(): Promise<void> {
    const p = this.partenaire();
    if (!p) return;
    const ok = await this.confirmDialog.demander({
      titre: `Supprimer ${p.nom}`,
      message: "Tous les tokens seront révoqués. Cette action est irréversible.",
      libelleConfirmer: "Supprimer définitivement",
      dangereux: true,
    });
    if (ok) {
      this.partenaireService.supprimer(p.id).subscribe(() => {
        this.toast.succes("Partenaire supprimé.");
        this.router.navigateByUrl("/banque/partenaires");
      });
    }
  }
}
