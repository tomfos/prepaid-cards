import { Component, input } from "@angular/core";
import { AppIcon } from "../icon/icon";

@Component({
  selector: "app-empty-state",
  imports: [AppIcon],
  template: `
    <div class="empty-state">
      <div class="empty-state__icon"><app-icon [nom]="icone()" [taille]="26" /></div>
      <p class="text-md">{{ titre() }}</p>
      @if (description()) {
        <p class="text-sm text-muted empty-state__desc">{{ description() }}</p>
      }
      <ng-content />
    </div>
  `,
  styles: [
    `
      .empty-state {
        display: flex;
        flex-direction: column;
        align-items: center;
        text-align: center;
        padding: var(--space-10) var(--space-6);
        color: var(--color-ink);
      }
      .empty-state__icon {
        width: 3.5rem;
        height: 3.5rem;
        border-radius: 50%;
        background: var(--color-surface-sunken);
        color: var(--color-ink-muted);
        display: flex;
        align-items: center;
        justify-content: center;
        margin-bottom: var(--space-4);
      }
      .empty-state__desc {
        max-width: 40ch;
        margin-top: var(--space-1);
      }
    `,
  ],
})
export class EmptyState {
  readonly icone = input<string>("search");
  readonly titre = input<string>("Aucun résultat trouvé");
  readonly description = input<string>("");
}
