import { Component, computed, input } from "@angular/core";

@Component({
  selector: "app-avatar",
  template: `<span class="avatar" [class.avatar--sm]="taille() === 'sm'">{{ initiales() }}</span>`,
  styles: [
    `
      .avatar {
        display: inline-flex;
        align-items: center;
        justify-content: center;
        width: 2rem;
        height: 2rem;
        border-radius: 50%;
        background: var(--color-primary-tint);
        color: var(--color-primary);
        font-weight: 700;
        font-size: var(--font-size-xs);
        flex-shrink: 0;
      }
      .avatar--sm {
        width: 1.5rem;
        height: 1.5rem;
        font-size: 9px;
      }
    `,
  ],
})
export class Avatar {
  readonly nom = input.required<string>();
  readonly taille = input<"sm" | "md">("md");

  readonly initiales = computed(() =>
    this.nom()
      .split(/[\s.]+/)
      .filter(Boolean)
      .slice(0, 2)
      .map((mot) => mot[0]?.toUpperCase())
      .join(""),
  );
}
