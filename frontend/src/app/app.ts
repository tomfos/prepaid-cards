import { Component, inject } from "@angular/core";
import { RouterOutlet } from "@angular/router";
import { TransactionService } from "./core/services";
import { ConfirmDialog, ToastContainer } from "./shared/components";

@Component({
  selector: "app-root",
  imports: [RouterOutlet, ToastContainer, ConfirmDialog],
  template: `
    <router-outlet />
    <app-toast-container />
    <app-confirm-dialog />
  `,
})
export class App {
  private readonly transactions = inject(TransactionService);

  constructor() {
    // Dynamisme temps réel du tableau de bord et du flux de transactions
    // (EF-TRX-01, EF-REP-03) — voir TransactionService pour le détail.
    this.transactions.demarrerSimulationTempsReel();
  }
}
