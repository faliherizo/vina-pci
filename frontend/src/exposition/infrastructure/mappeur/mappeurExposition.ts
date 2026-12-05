import type { Exposition, NouvelleExposition, ParametresExposition } from "../../domaine/modele/Exposition";
import type { ExpositionDto, ParametresExpositionDto } from "../dto/ExpositionDto";

export function versParametres(dto: ParametresExpositionDto): ParametresExposition {
  return { ...dto, catalogueTypesId: dto.catalogueTypesId ?? null, catalogueChirurgiensId: dto.catalogueChirurgiensId ?? null,
    chirurgiens: dto.chirurgiens ?? [] };
}

export function versExposition(dto: ExpositionDto): Exposition {
  const { precisions, ...exposition } = dto;
  return { ...exposition, fin: dto.fin ?? null, precisions: { chirurgienCode: precisions?.chirurgienCode ?? null,
    chirurgienNom: precisions?.chirurgienNom ?? null, typeChirurgie: precisions?.typeChirurgie ?? null } };
}

/** Un choix vide n'est pas transmis : l'API le refuse sur son champ. */
export function sansVides(nouvelle: NouvelleExposition): Readonly<Record<string, string>> {
  return Object.fromEntries(Object.entries(nouvelle).filter(([, valeur]) => valeur !== ""));
}
