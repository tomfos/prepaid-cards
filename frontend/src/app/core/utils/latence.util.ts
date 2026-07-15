import { Observable, of } from "rxjs";
import { delay } from "rxjs/operators";

/**
 * Simule la latence réseau d'un futur appel HTTP. Tous les services de
 * domaine passent par cette fonction pour leurs opérations d'écriture, afin
 * que l'UI (spinners, désactivation de boutons) se comporte déjà comme avec
 * un vrai backend. Remplacer par `HttpClient` ne changera aucune signature.
 */
export function simulerAppel<T>(valeur: T, ms = 350): Observable<T> {
  return of(valeur).pipe(delay(ms));
}
