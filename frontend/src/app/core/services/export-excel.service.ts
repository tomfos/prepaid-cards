import { Injectable } from "@angular/core";
import * as XLSX from "xlsx";

/**
 * Export Excel transversal (EF-REP-02) : toute liste de la plateforme
 * (KYC, transactions, partenaires, tokens, journaux...) peut être exportée
 * en un clic depuis un bouton dédié. Génération 100% côté navigateur — le
 * jour où les volumes deviendront trop lourds pour le poste client, ce
 * service basculera vers un appel backend asynchrone (file de messages,
 * cf. ENF-SCA-05) sans changer la signature `exporter()`.
 */
@Injectable({ providedIn: "root" })
export class ExportExcelService {
  exporter(nomFichier: string, feuilles: { nom: string; lignes: Record<string, unknown>[] }[]): void {
    const classeur = XLSX.utils.book_new();
    for (const feuille of feuilles) {
      const worksheet = XLSX.utils.json_to_sheet(feuille.lignes);
      XLSX.utils.book_append_sheet(classeur, worksheet, feuille.nom.slice(0, 31));
    }
    const horodatage = new Date().toISOString().slice(0, 16).replace(/[:T]/g, "-");
    XLSX.writeFile(classeur, `${nomFichier}_${horodatage}.xlsx`);
  }

  exporterListe(nomFichier: string, nomFeuille: string, lignes: Record<string, unknown>[]): void {
    this.exporter(nomFichier, [{ nom: nomFeuille, lignes }]);
  }
}
