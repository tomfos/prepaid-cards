/**
 * Génération du PAN à l'activation — règle de sécurité EF-CRT-03 / PCI DSS.
 *
 * Un PAN complet à 16 chiffres est calculé UNIQUEMENT à l'intérieur de cette
 * fonction, le temps de découper les blocs 1 et 4. Les blocs 2 et 3 ne sont
 * jamais placés dans une variable retournée, un objet d'état, un journal, un
 * localStorage/sessionStorage ou un cache : ils sont perdus dès la sortie de
 * cette fonction. Cette contrainte est intentionnelle et ne doit jamais être
 * contournée pour du "debug" ou de l'affichage, même temporaire.
 */
export function genererPanActivation(): { panBloc1: string; panBloc4: string } {
  const chiffreAleatoire = () => Math.floor(Math.random() * 10);
  const bloc = () =>
    Array.from({ length: 4 }, chiffreAleatoire).join("");

  // Les blocs 2 et 3 sont générés puis immédiatement ignorés (non capturés).
  const panBloc1 = bloc();
  bloc(); // bloc 2 — volontairement non assigné, jamais conservé
  bloc(); // bloc 3 — volontairement non assigné, jamais conservé
  const panBloc4 = bloc();

  return { panBloc1, panBloc4 };
}

/** Affichage exclusivement masqué : "1234 **** **** 5678". */
export function formaterPanMasque(panBloc1: string, panBloc4: string): string {
  return `${panBloc1} **** **** ${panBloc4}`;
}
