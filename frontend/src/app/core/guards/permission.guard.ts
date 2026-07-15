import { inject } from "@angular/core";
import { CanActivateFn, Router } from "@angular/router";
import { AuthService } from "../services/auth.service";
import { Permission, ProfilConnexion } from "../models";

/**
 * Guard générique lisant `route.data['permission']` et/ou `route.data['profils']`.
 * Principe du moindre privilège (§8) : toute route non couverte par une
 * permission explicite reste accessible aux seuls profils listés.
 */
export const permissionGuard: CanActivateFn = (route) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const session = auth.session();

  if (!session) {
    return router.createUrlTree(["/connexion"]);
  }

  const profilsAutorises = route.data["profils"] as ProfilConnexion[] | undefined;
  if (profilsAutorises && !profilsAutorises.includes(session.profil)) {
    return router.createUrlTree(["/acces-refuse"]);
  }

  const permissionRequise = route.data["permission"] as Permission | undefined;
  if (permissionRequise && !auth.aLaPermission(permissionRequise)) {
    return router.createUrlTree(["/acces-refuse"]);
  }

  return true;
};
