import { Component, inject } from "@angular/core";
import { ToastService } from "./toast.service";
import { AppIcon } from "../icon/icon";

@Component({
  selector: "app-toast-container",
  imports: [AppIcon],
  template: `
    <div class="toast-container">
      @for (toast of toasts.items(); track toast.id) {
        <div class="toast" [class]="'toast--' + toast.tone">
          <app-icon [nom]="toast.tone === 'success' ? 'check-circle' : toast.tone === 'critical' ? 'alert-circle' : 'alert-triangle'" [taille]="18" />
          <p class="text-sm">{{ toast.message }}</p>
          <button type="button" class="toast__close" (click)="toasts.fermer(toast.id)" aria-label="Fermer">
            <app-icon nom="x" [taille]="14" />
          </button>
        </div>
      }
    </div>
  `,
  styles: [
    `
      .toast-container {
        position: fixed;
        top: var(--space-6);
        right: var(--space-6);
        z-index: 1000;
        display: flex;
        flex-direction: column;
        gap: var(--space-3);
        max-width: 380px;
      }
      .toast {
        display: flex;
        align-items: flex-start;
        gap: var(--space-3);
        padding: var(--space-4);
        border-radius: var(--radius-md);
        background: var(--color-surface);
        box-shadow: var(--shadow-lg);
        border: 1px solid var(--color-line);
        animation: toast-in 200ms ease;
      }
      .toast p {
        flex: 1;
      }
      .toast--success {
        border-left: 3px solid var(--color-success);
        color: var(--color-ink);
      }
      .toast--success app-icon {
        color: var(--color-success);
      }
      .toast--critical {
        border-left: 3px solid var(--color-critical);
      }
      .toast--critical app-icon {
        color: var(--color-critical);
      }
      .toast--info app-icon {
        color: var(--color-primary);
      }
      .toast__close {
        background: none;
        border: none;
        color: var(--color-ink-muted);
        padding: 0;
        display: flex;
      }
      @keyframes toast-in {
        from {
          opacity: 0;
          transform: translateY(-8px);
        }
        to {
          opacity: 1;
          transform: translateY(0);
        }
      }
    `,
  ],
})
export class ToastContainer {
  readonly toasts = inject(ToastService);
}
