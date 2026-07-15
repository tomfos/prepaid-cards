import { inject } from "@angular/core";
import { CanActivateFn, Router } from "@angular/router";
import { AuthService } from "../services/auth.service";

/** Bloque l'accès à tout écran interne/partenaire tant qu'aucune session n'est ouverte. */
export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (auth.estConnecte()) {
    auth.signalerActivite();
    return true;
  }
  return router.createUrlTree(["/connexion"], { queryParams: { retour: state.url } });
};
