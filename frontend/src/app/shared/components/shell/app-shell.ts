import { toSignal } from "@angular/core/rxjs-interop";
import { Component, computed, effect, inject, input, output, signal } from "@angular/core";
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from "@angular/router";
import { filter, map } from "rxjs/operators";
import { AppIcon } from "../icon/icon";
import { Avatar } from "../avatar/avatar";
import { NavItem, SectionNav } from "./nav-item.model";

@Component({
  selector: "app-shell",
  imports: [RouterLink, RouterLinkActive, RouterOutlet, AppIcon, Avatar],
  templateUrl: "./app-shell.html",
  styleUrl: "./app-shell.scss",
})
export class AppShell {
  private readonly router = inject(Router);

  readonly marque = input<string>("Afriland First Bank");
  readonly sousMarque = input<string>("Plateforme Cartes Prépayées");
  readonly sections = input.required<SectionNav[]>();

  readonly fil = input<string[]>([]);
  readonly badgeContexte = input<string>("");
  readonly badgeContexteType = input<"primary" | "warning">("primary");

  readonly nomUtilisateur = input<string>("");
  readonly roleUtilisateur = input<string>("");

  readonly deconnexion = output<void>();

  readonly ouvertMobile = signal(false);
  basculerMobile(): void {
    this.ouvertMobile.update((v) => !v);
  }
  fermerMobile(): void {
    this.ouvertMobile.set(false);
  }

  private readonly urlActuelle = toSignal(
    this.router.events.pipe(
      filter((e): e is NavigationEnd => e instanceof NavigationEnd),
      map((e) => e.urlAfterRedirects),
    ),
    { initialValue: this.router.url },
  );

  /** Referme le menu mobile automatiquement dès qu'on navigue vers un nouvel écran. */
  private readonly fermetureAutoMobile = effect(() => {
    this.urlActuelle();
    this.ouvertMobile.set(false);
  });

  /** Élément de nav correspondant à la page affichée — donne une identité visuelle (icône) à chaque écran. */
  readonly itemActif = computed<NavItem | undefined>(() => {
    const url = this.urlActuelle().split("?")[0];
    const tousLesItems = this.sections().flatMap((s) => s.items);
    const correspondances = tousLesItems.filter((item) => url === item.route || url.startsWith(item.route + "/"));
    return correspondances.sort((a, b) => b.route.length - a.route.length)[0];
  });
}
