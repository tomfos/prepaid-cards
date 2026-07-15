import { Injectable, signal } from "@angular/core";

export type ToneToast = "success" | "critical" | "info";

export interface ToastItem {
  id: string;
  message: string;
  tone: ToneToast;
}

/** Retours visuels courts après une action (succès/échec) — jamais bloquants. */
@Injectable({ providedIn: "root" })
export class ToastService {
  private readonly _items = signal<ToastItem[]>([]);
  readonly items = this._items.asReadonly();

  succes(message: string): void {
    this.pousser(message, "success");
  }
  erreur(message: string): void {
    this.pousser(message, "critical");
  }
  info(message: string): void {
    this.pousser(message, "info");
  }

  fermer(id: string): void {
    this._items.update((arr) => arr.filter((t) => t.id !== id));
  }

  private pousser(message: string, tone: ToneToast): void {
    const id = crypto.randomUUID();
    this._items.update((arr) => [...arr, { id, message, tone }]);
    setTimeout(() => this.fermer(id), 4500);
  }
}
