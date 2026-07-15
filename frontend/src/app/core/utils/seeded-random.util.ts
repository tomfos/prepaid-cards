/**
 * Générateur pseudo-aléatoire déterministe (mulberry32) : les données de
 * démonstration restent stables d'un rechargement à l'autre, ce qui facilite
 * les démonstrations et évite des KPI qui "sautent" sans raison métier.
 */
export function creerGenerateurSeed(graine: number) {
  let a = graine;
  return function next(): number {
    a |= 0;
    a = (a + 0x6d2b79f5) | 0;
    let t = Math.imul(a ^ (a >>> 15), 1 | a);
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

export function creerUtilsAleatoires(graine: number) {
  const rnd = creerGenerateurSeed(graine);
  return {
    entier(min: number, max: number): number {
      return Math.floor(rnd() * (max - min + 1)) + min;
    },
    parmi<T>(items: readonly T[]): T {
      return items[Math.floor(rnd() * items.length)];
    },
    ponderePar(poids: number[]): number {
      const total = poids.reduce((a, b) => a + b, 0);
      let seuil = rnd() * total;
      for (let i = 0; i < poids.length; i++) {
        seuil -= poids[i];
        if (seuil <= 0) return i;
      }
      return poids.length - 1;
    },
    booleen(probabiliteVrai = 0.5): boolean {
      return rnd() < probabiliteVrai;
    },
    valeur(): number {
      return rnd();
    },
  };
}
