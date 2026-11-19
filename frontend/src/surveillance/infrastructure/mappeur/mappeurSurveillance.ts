import { ACQUISITIONS } from "../../domaine/modele/Surveillance";
import type {
  Cas, ChoixDecision, Critere, Definition, DetailCas, NouvelleDefinition, ParametresSurveillance, SaisieCas,
} from "../../domaine/modele/Surveillance";
import type { CasDto, CritereDto, DefinitionDto, DetailCasDto, ParametresSurveillanceDto } from "../dto/SurveillanceDto";

export function versDefinition(dto: DefinitionDto): Definition {
  return { ...dto, versions: dto.versions.map((version) => ({ numero: version.numero, auteur: version.auteur,
    effetDu: version.effetDu ?? null, approbateur: version.approbateur ?? null,
    criteres: version.criteres.map((critere) => ({ type: critere.type, valeurs: critere.valeurs, heures: critere.heures ?? null,
      ...(critere.heuresRetrait == null ? {} : { heuresRetrait: critere.heuresRetrait }) })) })) };
}

export function versParametres(dto: ParametresSurveillanceDto): ParametresSurveillance {
  return { catalogueProgrammesId: dto.catalogueProgrammesId ?? null, catalogues: dto.catalogues, ...dto.valeurs,
    workflow: { catalogueEtatsId: dto.workflow.catalogueEtatsId ?? null, catalogueMotifsId: dto.workflow.catalogueMotifsId ?? null,
      etatInitialId: dto.workflow.etatInitialId ?? null, transitions: dto.workflow.transitions } };
}

/** Un cas sans détection est déclaré : son auteur est alors toujours renseigné par l'API. */
export function versCas(dto: CasDto): Cas {
  return { id: dto.id, patientId: dto.patientId, programmeId: dto.programmeId, installationId: dto.installationId ?? null,
    debut: dto.debut, signaleLe: dto.signaleLe, etatId: dto.etatId ?? null, version: dto.version,
    acquisition: ACQUISITIONS.find((acquisition) => acquisition === dto.acquisition) ?? "INDETERMINEE",
    origine: dto.detection == null ? { nature: "declaration", auteur: dto.declarePar ?? "" }
      : { nature: "detection", numeroVersion: dto.detection.numeroVersion } };
}

export function versDetailCas(dto: DetailCasDto): DetailCas {
  return { cas: versCas(dto.cas), decisions: dto.decisions.map((decision) => ({ ...decision,
    numeroVersion: decision.numeroVersion ?? null })) };
}

/** Une valeur non choisie n'est pas transmise : l'API la refuse sur son champ. */
export function versDemandeSaisie(saisie: SaisieCas): Readonly<Record<string, string>> {
  return Object.fromEntries(Object.entries({ programmeId: saisie.programmeId, installationId: saisie.installationId,
    debut: saisie.debut }).filter(([, valeur]) => valeur !== ""));
}

export function versDemandeDecision(version: number, choix: ChoixDecision): Readonly<Record<string, unknown>> {
  return { version, ...versDemandeSaisieChoix(choix) };
}

function versDemandeSaisieChoix(choix: ChoixDecision): Readonly<Record<string, string>> {
  return Object.fromEntries(Object.entries(choix).filter(([, valeur]) => valeur !== ""));
}

/** Le libellé saisi devient le libellé fr-CA ; un programme non choisi n'est pas transmis (400 sur `programmeId`). */
export function versDemandeDefinition(nouvelle: NouvelleDefinition): Readonly<Record<string, unknown>> {
  return { code: nouvelle.code, libelles: nouvelle.libelle === "" ? {} : { "fr-CA": nouvelle.libelle },
    ...(nouvelle.programmeId === "" ? {} : { programmeId: nouvelle.programmeId }) };
}

export function versDemandeCriteres(criteres: readonly Critere[]): { readonly criteres: readonly CritereDto[] } {
  return { criteres: criteres.map((critere) => ({ type: critere.type, valeurs: critere.valeurs,
    ...(critere.heures === null ? {} : { heures: critere.heures }),
    ...(critere.heuresRetrait === undefined ? {} : { heuresRetrait: critere.heuresRetrait }) })) };
}
