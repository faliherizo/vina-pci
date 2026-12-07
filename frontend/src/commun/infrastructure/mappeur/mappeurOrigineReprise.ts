import type { OrigineReprise } from "../../domaine/modele/OrigineReprise";
import type { OrigineRepriseDto } from "../dto/OrigineRepriseDto";

/** Origine d'une réponse de l'API ; un champ absent devient null. */
export function versOrigineReprise(dto: OrigineRepriseDto | null | undefined): OrigineReprise | null {
  if (dto == null) return null;
  return { notes: dto.notes ?? null, prelevementLe: dto.prelevementLe ?? null, resultat: dto.resultat ?? null };
}
