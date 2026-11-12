import type { Critere, Definition, NouvelleDefinition, ParametresSurveillance } from "../../domaine/modele/Surveillance";
import type { CritereDto, DefinitionDto, ParametresSurveillanceDto } from "../dto/SurveillanceDto";

export function versDefinition(dto: DefinitionDto): Definition {
  return { ...dto, versions: dto.versions.map((version) => ({ numero: version.numero, auteur: version.auteur,
    effetDu: version.effetDu ?? null, approbateur: version.approbateur ?? null,
    criteres: version.criteres.map((critere) => ({ type: critere.type, valeurs: critere.valeurs, heures: critere.heures ?? null })) })) };
}

export function versParametres(dto: ParametresSurveillanceDto): ParametresSurveillance {
  return { ...dto, catalogueProgrammesId: dto.catalogueProgrammesId ?? null };
}

/** Le libellé saisi devient le libellé fr-CA ; un programme non choisi n'est pas transmis (400 sur `programmeId`). */
export function versDemandeDefinition(nouvelle: NouvelleDefinition): Readonly<Record<string, unknown>> {
  return { code: nouvelle.code, libelles: nouvelle.libelle === "" ? {} : { "fr-CA": nouvelle.libelle },
    ...(nouvelle.programmeId === "" ? {} : { programmeId: nouvelle.programmeId }) };
}

export function versDemandeCriteres(criteres: readonly Critere[]): { readonly criteres: readonly CritereDto[] } {
  return { criteres: criteres.map((critere) => ({ type: critere.type, valeurs: critere.valeurs,
    ...(critere.heures === null ? {} : { heures: critere.heures }) })) };
}
