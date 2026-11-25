import type { CriteresRapportMortalite, LigneMortalite, RapportMortalite, ValeurLibellee } from "../../domaine/modele/Mortalite";
import type { LigneMortaliteDto, RapportMortaliteDto, ValeurDto } from "../dto/MortaliteDto";

function versLigne(dto: LigneMortaliteDto): LigneMortalite {
  return { deces: dto.deces, portages: dto.portages, estAssocie: dto.associe,
    diagnostics: dto.diagnostics.map(({ nosocomial, ...diagnostic }) => ({ ...diagnostic, estNosocomial: nosocomial })) };
}

export function versRapport(dto: RapportMortaliteDto): RapportMortalite {
  return { totaux: dto.totaux, elements: dto.lignes.elements.map(versLigne), page: dto.lignes.page, totalPages: dto.lignes.totalPages };
}

export function versValeur(dto: ValeurDto): ValeurLibellee {
  return { id: dto.id, code: dto.code, libelles: dto.libelles };
}

/** Une borne ou une installation vide n'est pas transmise : l'API refuse la borne manquante sur son champ. */
export function parametresRapport(criteres: CriteresRapportMortalite): string {
  const parametres = new URLSearchParams();
  if (criteres.debut !== "") parametres.set("debut", criteres.debut);
  if (criteres.fin !== "") parametres.set("fin", criteres.fin);
  if (criteres.installationId !== "") parametres.set("installationId", criteres.installationId);
  parametres.set("page", String(criteres.page));
  return parametres.toString();
}
