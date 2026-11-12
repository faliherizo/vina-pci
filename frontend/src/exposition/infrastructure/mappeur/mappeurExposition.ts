import type { Exposition, NouvelleExposition, ParametresExposition } from "../../domaine/modele/Exposition";
import type { ExpositionDto, ParametresExpositionDto } from "../dto/ExpositionDto";

export function versParametres(dto: ParametresExpositionDto): ParametresExposition {
  return { ...dto, catalogueTypesId: dto.catalogueTypesId ?? null };
}

export function versExposition(dto: ExpositionDto): Exposition {
  return { ...dto, fin: dto.fin ?? null };
}

/** Un choix vide n'est pas transmis : l'API le refuse sur son champ. */
export function sansVides(nouvelle: NouvelleExposition): Readonly<Record<string, string>> {
  return Object.fromEntries(Object.entries(nouvelle).filter(([, valeur]) => valeur !== ""));
}
