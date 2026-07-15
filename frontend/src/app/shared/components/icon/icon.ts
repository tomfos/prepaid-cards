import { Component, input } from "@angular/core";

/**
 * Jeu d'icônes minimal (trait, style Feather) intégré en inline SVG — aucune
 * dépendance externe, entièrement recolorable via `currentColor`.
 */
@Component({
  selector: "app-icon",
  template: `
    <svg
      [attr.width]="taille()"
      [attr.height]="taille()"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      [attr.stroke-width]="epaisseur()"
      stroke-linecap="round"
      stroke-linejoin="round"
      aria-hidden="true"
    >
      @switch (nom()) {
        @case ("home") { <path d="M3 11.5 12 4l9 7.5" /><path d="M5 10v9a1 1 0 0 0 1 1h4v-6h4v6h4a1 1 0 0 0 1-1v-9" /> }
        @case ("file-text") { <path d="M14 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V8z" /><path d="M14 3v5h5" /><path d="M9 13h6M9 17h6M9 9h2" /> }
        @case ("credit-card") { <rect x="2.5" y="5.5" width="19" height="13" rx="2" /><path d="M2.5 10h19" /><path d="M6 14.5h4" /> }
        @case ("building") { <rect x="4" y="3" width="16" height="18" rx="1" /><path d="M9 8h1M14 8h1M9 12h1M14 12h1M9 16h1M14 16h1" /><path d="M10 21v-4h4v4" /> }
        @case ("users") { <path d="M8 12a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7Z" /><path d="M2.5 20a5.5 5.5 0 0 1 11 0" /><path d="M15.5 8.5a3 3 0 1 1 0-6" /><path d="M17 14a5 5 0 0 1 5 5.5" /> }
        @case ("key") { <circle cx="7.5" cy="15.5" r="4.5" /><path d="M11 12 20.5 2.5" /><path d="M16 7l2 2M19 4l2 2" /> }
        @case ("activity") { <path d="M3 12h4l2.5 8L14 4l2.5 8H21" /> }
        @case ("bell") { <path d="M6 9a6 6 0 0 1 12 0c0 5 2 6 2 6H4s2-1 2-6Z" /><path d="M10 20a2 2 0 0 0 4 0" /> }
        @case ("settings") { <circle cx="12" cy="12" r="3" /><path d="M19.4 13.5a1.7 1.7 0 0 0 .3 1.9l.1.1a2 2 0 1 1-2.9 2.9l-.1-.1a1.7 1.7 0 0 0-1.9-.3 1.7 1.7 0 0 0-1 1.6V19a2 2 0 1 1-4 0v-.1a1.7 1.7 0 0 0-1-1.6 1.7 1.7 0 0 0-1.9.3l-.1.1a2 2 0 1 1-2.9-2.9l.1-.1a1.7 1.7 0 0 0 .3-1.9 1.7 1.7 0 0 0-1.6-1H4a2 2 0 1 1 0-4h.1a1.7 1.7 0 0 0 1.6-1 1.7 1.7 0 0 0-.3-1.9l-.1-.1a2 2 0 1 1 2.9-2.9l.1.1a1.7 1.7 0 0 0 1.9.3H10a1.7 1.7 0 0 0 1-1.6V4a2 2 0 1 1 4 0v.1a1.7 1.7 0 0 0 1 1.6 1.7 1.7 0 0 0 1.9-.3l.1-.1a2 2 0 1 1 2.9 2.9l-.1.1a1.7 1.7 0 0 0-.3 1.9V10a1.7 1.7 0 0 0 1.6 1H20a2 2 0 1 1 0 4h-.1a1.7 1.7 0 0 0-1.6 1Z" /> }
        @case ("download") { <path d="M12 3v13" /><path d="m6.5 11 5.5 5.5L17.5 11" /><path d="M4 20.5h16" /> }
        @case ("plus") { <path d="M12 5v14M5 12h14" /> }
        @case ("search") { <circle cx="11" cy="11" r="7" /><path d="m20.5 20.5-4.3-4.3" /> }
        @case ("logout") { <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" /><path d="m16 17 5-5-5-5" /><path d="M21 12H9" /> }
        @case ("chevron-right") { <path d="m9 6 6 6-6 6" /> }
        @case ("chevron-down") { <path d="m6 9 6 6 6-6" /> }
        @case ("chevron-left") { <path d="m15 6-6 6 6 6" /> }
        @case ("check") { <path d="M20 6 9 17l-5-5" /> }
        @case ("check-circle") { <circle cx="12" cy="12" r="9" /><path d="m8.5 12.5 2.5 2.5 4.5-5.5" /> }
        @case ("alert-triangle") { <path d="M12 4 2.5 20h19L12 4Z" /><path d="M12 10.5v4M12 17.5h.01" /> }
        @case ("alert-circle") { <circle cx="12" cy="12" r="9" /><path d="M12 8v5M12 16h.01" /> }
        @case ("clock") { <circle cx="12" cy="12" r="9" /><path d="M12 7v5l3.5 2" /> }
        @case ("shield") { <path d="M12 3 4.5 6v6c0 4.5 3 7.5 7.5 9 4.5-1.5 7.5-4.5 7.5-9V6L12 3Z" /><path d="m8.5 12 2.3 2.3L15.5 9.5" /> }
        @case ("link") { <path d="M9.5 14.5 14.5 9.5" /><path d="M11 6.5 12.5 5A3.5 3.5 0 0 1 17.5 10L16 11.5" /><path d="M13 17.5 11.5 19A3.5 3.5 0 0 1 6.5 14L8 12.5" /> }
        @case ("camera") { <path d="M4 8.5a1 1 0 0 1 1-1h2l1.3-2h7.4l1.3 2h2a1 1 0 0 1 1 1V18a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V8.5Z" /><circle cx="12" cy="13" r="3.3" /> }
        @case ("upload") { <path d="M12 16V3" /><path d="m6.5 8 5.5-5.5L17.5 8" /><path d="M4 20.5h16" /> }
        @case ("trash") { <path d="M4 7h16" /><path d="M9 7V4.5A1.5 1.5 0 0 1 10.5 3h3A1.5 1.5 0 0 1 15 4.5V7" /><path d="M6 7l1 13.5A1.5 1.5 0 0 0 8.5 22h7a1.5 1.5 0 0 0 1.5-1.5L18 7" /><path d="M10 11v6M14 11v6" /> }
        @case ("edit") { <path d="M4 20h4.5L20 8.5a2.1 2.1 0 0 0-4.5-4.5L4 15.5V20Z" /><path d="M13.5 6 18 10.5" /> }
        @case ("eye") { <path d="M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12Z" /><circle cx="12" cy="12" r="3" /> }
        @case ("eye-off") { <path d="M3 3l18 18" /><path d="M10.6 5.6A10.6 10.6 0 0 1 12 5.5c6 0 9.5 6.5 9.5 6.5a15 15 0 0 1-3 3.7M6.6 6.6C4 8.3 2.5 12 2.5 12S6 18.5 12 18.5a10 10 0 0 0 3.4-.6" /><path d="M9.9 10a3 3 0 0 0 4.2 4.2" /> }
        @case ("x") { <path d="M6 6l12 12M18 6 6 18" /> }
        @case ("menu") { <path d="M4 6h16M4 12h16M4 18h16" /> }
        @case ("refresh") { <path d="M20 11a8 8 0 0 0-14.6-4.6M4 13a8 8 0 0 0 14.6 4.6" /><path d="M20 4v4h-4M4 20v-4h4" /> }
        @case ("filter") { <path d="M4 5h16l-6 7.5V19l-4 2v-8.5L4 5Z" /> }
        @case ("arrow-up-right") { <path d="M7 17 17 7M9 7h8v8" /> }
        @case ("arrow-down-right") { <path d="M7 7l10 10M17 7v10H7" /> }
        @case ("wallet") { <path d="M3 7.5A1.5 1.5 0 0 1 4.5 6h13A1.5 1.5 0 0 1 19 7.5V9h-4a3 3 0 0 0 0 6h4v1.5a1.5 1.5 0 0 1-1.5 1.5h-13A1.5 1.5 0 0 1 3 16.5v-9Z" /><path d="M19 10v4h-3.5a2 2 0 0 1 0-4H19Z" /> }
        @case ("layers") { <path d="M12 3 3 8l9 5 9-5-9-5Z" /><path d="m3 13 9 5 9-5" /><path d="m3 17.5 9 5 9-5" /> }
        @case ("zap") { <path d="M13 2 4 14h6l-1 8 9-12h-6l1-8Z" /> }
        @case ("send") { <path d="m3 11 18-8-8 18-2.5-7L3 11Z" /> }
        @case ("mail") { <rect x="3" y="5.5" width="18" height="13" rx="1.5" /><path d="m4 6.5 8 6.5 8-6.5" /> }
        @case ("message-square") { <path d="M4 4h16v11H8l-4 4V4Z" /> }
        @case ("smartphone") { <rect x="7" y="2.5" width="10" height="19" rx="2" /><path d="M11 19h2" /> }
        @case ("globe") { <circle cx="12" cy="12" r="9" /><path d="M3 12h18M12 3c2.5 2.7 2.5 15.3 0 18M12 3c-2.5 2.7-2.5 15.3 0 18" /> }
        @case ("bar-chart") { <path d="M5 20V10M12 20V4M19 20v-7" /> }
        @case ("pie-chart") { <path d="M12 3v9l7.5 4.5" /><path d="M20.9 13A9 9 0 1 1 12 3" /> }
        @case ("lock") { <rect x="4.5" y="11" width="15" height="9.5" rx="1.5" /><path d="M8 11V7a4 4 0 0 1 8 0v4" /> }
        @case ("user-check") { <circle cx="9" cy="8.5" r="3.5" /><path d="M2.5 20a6.5 6.5 0 0 1 13 0" /><path d="m16 12 2 2 4-4" /> }
        @case ("ban") { <circle cx="12" cy="12" r="9" /><path d="m6 6 12 12" /> }
        @case ("trending-up") { <path d="M3 16.5 10 9.5l4 4 7-7" /><path d="M15 6.5h6v6" /> }
        @case ("server") { <rect x="3" y="4" width="18" height="6.5" rx="1.5" /><rect x="3" y="13.5" width="18" height="6.5" rx="1.5" /><path d="M7 7.2h.01M7 16.7h.01" /> }
        @case ("database") { <ellipse cx="12" cy="6" rx="8" ry="3" /><path d="M4 6v6c0 1.7 3.6 3 8 3s8-1.3 8-3V6" /><path d="M4 12v6c0 1.7 3.6 3 8 3s8-1.3 8-3v-6" /> }
        @case ("id-card") { <rect x="2.5" y="5" width="19" height="14" rx="2" /><circle cx="8" cy="11" r="2" /><path d="M5.5 16c.5-1.7 2-2.5 2.5-2.5s2 .8 2.5 2.5" /><path d="M14 9.5h4M14 13h4M14 16h2.5" /> }
      }
    </svg>
  `,
})
export class AppIcon {
  readonly nom = input.required<string>();
  readonly taille = input<number>(14);
  readonly epaisseur = input<number>(1.8);
}
