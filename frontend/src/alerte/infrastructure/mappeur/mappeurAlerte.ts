import type { Alerte, LeveePortage, NouveauPortage, ParametresAlerte, Portage } from "../../domaine/modele/Alerte";
import type { AlerteDto, ParametresAlerteDto, PortageDto } from "../dto/AlerteDto";

export function versParametres(dto: ParametresAlerteDto): ParametresAlerte {
  return { ...dto, catalogueAgentsId: dto.catalogueAgentsId ?? null, catalogueMotifsFinId: dto.catalogueMotifsFinId ?? null };
}

/** Une levée n'est affichée que complète (fin et motif) : la base interdit l'une sans l'autre. */
export function versPortage(dto: PortageDto): Portage {
  return { id: dto.id, agentId: dto.agentId, debut: dto.debut, casId: dto.casId ?? null, declarePar: dto.declarePar,
    levee: dto.fin != null && dto.motifFinId != null ? { fin: dto.fin, motifFinId: dto.motifFinId } : null };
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
