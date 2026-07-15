import { Injectable, signal } from "@angular/core";

export interface DemandeConfirmation {
  titre: string;
  message: string;
  libelleConfirmer?: string;
  libelleAnnuler?: string;
  dangereux?: boolean;
}

interface EtatConfirmation extends DemandeConfirmation {
  resoudre: (valeur: boolean) => void;
}

/** Confirmation d'actions sensibles (suspendre, révoquer, supprimer...) via une seule boîte de dialogue globale. */
@Injectable({ providedIn: "root" })
export class ConfirmDialogService {
  private readonly _etat = signal<EtatConfirmation | null>(null);
  readonly etat = this._etat.asReadonly();

  demander(demande: DemandeConfirmation): Promise<boolean> {
    return new Promise((resoudre) => {
      this._etat.set({ ...demande, resoudre });
    });
  }

  repondre(valeur: boolean): void {
    this._etat()?.resoudre(valeur);
    this._etat.set(null);
  }
}
