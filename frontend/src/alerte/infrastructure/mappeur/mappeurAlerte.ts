import type { Alerte, Contact, LeveePortage, NouveauPortage, ParametresAlerte, Portage, SuiviContacts } from "../../domaine/modele/Alerte";
import { versOrigineReprise } from "../../../commun/infrastructure/mappeur/mappeurOrigineReprise";
import type { AlerteDto, ContactDto, ParametresAlerteDto, PortageDto } from "../dto/AlerteDto";

export function versParametres(dto: ParametresAlerteDto): ParametresAlerte {
  return { ...dto, catalogueAgentsId: dto.catalogueAgentsId ?? null, catalogueMotifsFinId: dto.catalogueMotifsFinId ?? null };
}

/** Une levée n'est affichée que complète (fin et motif) : la base interdit l'une sans l'autre. */
export function versPortage(dto: PortageDto): Portage {
  return { id: dto.id, patientId: dto.patientId, agentId: dto.agentId, debut: dto.debut, casId: dto.casId ?? null, declarePar: dto.declarePar,
    levee: dto.fin != null && dto.motifFinId != null ? { fin: dto.fin, motifFinId: dto.motifFinId } : null,
    origine: versOrigineReprise(dto.origine) };
}

/** Un accusé n'est affiché que complet (auteur et moment), comme l'impose la base. */
export function versAlerte(dto: AlerteDto): Alerte {
  return { id: dto.id, patientId: dto.patientId, agentId: dto.agentId, installationId: dto.installationId, nature: dto.nature,
    moment: dto.moment, emiseLe: dto.emiseLe,
    accuse: dto.accusePar != null && dto.accuseLe != null ? { par: dto.accusePar, le: dto.accuseLe } : null };
}

/** Une valeur non choisie n'est pas transmise : l'API la refuse sur son champ. */
export function sansVides(saisie: NouveauPortage | LeveePortage): Readonly<Record<string, string>> {
  return Object.fromEntries(Object.entries(saisie).filter(([, valeur]) => valeur !== ""));
}

/** Unité libellée d'après le référentiel du tenant ; une unité retirée garde son identifiant. */
export function versContact(dto: ContactDto, unites: ReadonlyMap<string, string>): Contact {
  return { patientId: dto.patientId, minutes: dto.minutes, estSuivi: dto.estSuivi,
    expositions: dto.expositions.map((exposition) => ({ unite: unites.get(exposition.uniteId) ?? exposition.uniteId,
      debut: exposition.debut, fin: exposition.fin, minutes: exposition.minutes })) };
}

/** Patients toujours transmis ; agent et début omis s'ils sont vides, refusés alors par l'API sur leur champ. */
export function versSuivi(suivi: SuiviContacts): Readonly<Record<string, unknown>> {
  return { patients: suivi.patients, ...sansVides({ agentId: suivi.agentId, debut: suivi.debut }) };
}
