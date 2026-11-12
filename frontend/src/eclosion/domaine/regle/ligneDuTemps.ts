import type { DetailEclosion } from "../modele/Eclosion";

export type NatureJalon = "ouverture" | "cas" | "cloture";

/** Étape de la ligne du temps : nature, date (ISO) et, pour un cas, son rattachement. */
export interface Jalon {
  readonly nature: NatureJalon;
  readonly date: string;
  readonly casId?: string;
  readonly justification?: string;
}

const RANG: Readonly<Record<NatureJalon, number>> = { ouverture: 0, cas: 1, cloture: 2 };

/**
 * Ligne du temps de l'éclosion (EF-008, CA-4) : ouverture, cas par date de début, clôture, dans l'ordre chronologique ; à date
 * égale, l'ouverture précède les cas, qui précèdent la clôture. Un cas illisible (sans date) est placé à sa date de rattachement.
 */
export function ligneDuTemps(detail: DetailEclosion): readonly Jalon[] {
  const jalons: Jalon[] = [{ nature: "ouverture", date: detail.eclosion.debut },
    ...detail.cas.map((cas) => ({ nature: "cas" as const, date: cas.debut ?? cas.rattacheLe.slice(0, 10), casId: cas.casId,
      justification: cas.justification }))];
  if (detail.eclosion.fin !== null) jalons.push({ nature: "cloture", date: detail.eclosion.fin });
  return jalons.sort((a, b) => a.date.localeCompare(b.date) || RANG[a.nature] - RANG[b.nature]);
}
