/** Formatage FR cohérent avec les maquettes (ex. "05 juil. 26, 18:19"). */
const FORMATEUR_DATE_HEURE = new Intl.DateTimeFormat("fr-FR", {
  day: "2-digit",
  month: "short",
  year: "2-digit",
  hour: "2-digit",
  minute: "2-digit",
});

const FORMATEUR_DATE = new Intl.DateTimeFormat("fr-FR", {
  day: "2-digit",
  month: "long",
  year: "numeric",
});

const FORMATEUR_DATE_COURTE = new Intl.DateTimeFormat("fr-FR", {
  day: "2-digit",
  month: "2-digit",
  year: "numeric",
});

export function formaterDateHeure(iso: string): string {
  return FORMATEUR_DATE_HEURE.format(new Date(iso));
}

export function formaterDate(iso: string): string {
  return FORMATEUR_DATE.format(new Date(iso));
}

export function formaterDateCourte(iso: string): string {
  return FORMATEUR_DATE_COURTE.format(new Date(iso));
}

/** "il y a 3 min", "il y a 2 h" — pour les flux d'activité récente. */
export function ilYA(iso: string): string {
  const diffMs = Date.now() - new Date(iso).getTime();
  const minutes = Math.floor(diffMs / 60000);
  if (minutes < 1) return "à l'instant";
  if (minutes < 60) return `il y a ${minutes} min`;
  const heures = Math.floor(minutes / 60);
  if (heures < 24) return `il y a ${heures} h`;
  const jours = Math.floor(heures / 24);
  if (jours < 30) return `il y a ${jours} j`;
  return formaterDateCourte(iso);
}

export function isoMaintenant(): string {
  return new Date().toISOString();
}

export function isoIlYA(minutes: number): string {
  return new Date(Date.now() - minutes * 60_000).toISOString();
}

export function isoIlYAJours(jours: number): string {
  return new Date(Date.now() - jours * 86_400_000).toISOString();
}
