import { Component, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { DocumentService, ExportExcelService } from "../../../core/services";
import { formaterDateHeure } from "../../../core/utils";
import { AppIcon, FieldHelp, PageHeader, ToastService } from "../../../shared/components";

type OngletParametres = "rapatriement" | "tokens" | "securite" | "sauvegarde";

@Component({
  selector: "app-bank-settings",
  imports: [FormsModule, AppIcon, FieldHelp, PageHeader],
  templateUrl: "./bank-settings.html",
  styleUrl: "./bank-settings.scss",
})
export class BankSettings {
  private readonly documentService = inject(DocumentService);
  private readonly toast = inject(ToastService);
  private readonly exportExcel = inject(ExportExcelService);

  readonly onglet = signal<OngletParametres>("rapatriement");
  readonly enCoursRapatriement = signal(false);
  readonly etatDocuments = this.documentService.enAttenteRapatriement;

  frequenceRapatriementHeures = 6;
  retentionMinIOJours = 30;

  dureeVieTokenJours = 365;
  seuilAlerteExpirationJours = 15;

  dureeSessionInactiveMinutes = 25;
  mfaAdminsActive = true;

  lancerRapatriementMaintenant(): void {
    this.enCoursRapatriement.set(true);
    this.documentService.lancerRapatriement().subscribe((res) => {
      this.enCoursRapatriement.set(false);
      this.toast.succes(`${res.traites} document(s) rapatrié(s) vers le NAS, ${res.echecs} échec(s) journalisé(s).`);
    });
  }

  enregistrerParametre(libelle: string): void {
    this.toast.succes(`Paramètre "${libelle}" mis à jour.`);
  }

  simulerSauvegarde(): void {
    this.toast.succes("Sauvegarde complète lancée avec succès. Elle sera disponible dans le centre de restauration.");
  }

  exporterDocumentsNas(): void {
    this.exportExcel.exporterListe(
      "documents_nas",
      "Documents",
      this.documentService.documents().map((d) => ({
        dossier_id: d.dossierId,
        type: d.type,
        bucket: d.bucket,
        uri_minio: d.uriMinIO,
        reference_nas: d.referenceNAS ?? "—",
        statut_rapatriement: d.statutRapatriement,
        date_depot: formaterDateHeure(d.dateDepot),
        date_rapatriement: d.dateRapatriement ? formaterDateHeure(d.dateRapatriement) : "—",
      })),
    );
  }
}
