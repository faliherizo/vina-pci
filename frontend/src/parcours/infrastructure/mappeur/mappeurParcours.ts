import type { Sejour } from "../../domaine/modele/Parcours";
import type { SejourDto } from "../dto/ParcoursDto";

/** Libellés lus de l'API (installations, unités) ; un identifiant inconnu (hors portée, supprimé) reste affiché tel quel. */
export interface Libelles {
  readonly installations: ReadonlyMap<string, string>;
  readonly unites: ReadonlyMap<string, string>;
}

export function versSejour(dto: SejourDto, libelles: Libelles): Sejour {
  const unite = (id: string) => libelles.unites.get(id) ?? id;
  return {
    id: dto.id, installation: libelles.installations.get(dto.installationId) ?? dto.installationId, numeroVisite: dto.numeroVisite,
    admisLe: dto.admisLe, sortiLe: dto.sortiLe ?? null,
    uniteCourante: dto.uniteCouranteId === undefined || dto.uniteCouranteId === null ? null : unite(dto.uniteCouranteId),
    mouvements: dto.mouvements.map((mouvement) => ({ unite: unite(mouvement.uniteId), debut: mouvement.debut, nature: mouvement.nature,
      annuleLe: mouvement.annuleLe ?? null })),
  };
}
