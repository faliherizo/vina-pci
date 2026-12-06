import type { CasCandidat, CasRattache, DetailEclosion, Eclosion, NouvelleEclosion, ParametresEclosion } from "../../domaine/modele/Eclosion";
import type { CasDto, CasRattacheDto, DetailEclosionDto, EclosionDto, ParametresEclosionDto } from "../dto/EclosionDto";

export function versParametres(dto: ParametresEclosionDto): ParametresEclosion {
  return { ...dto, catalogueCategoriesId: dto.catalogueCategoriesId ?? null, catalogueAgentsId: dto.catalogueAgentsId ?? null,
    catalogueMesuresId: dto.catalogueMesuresId ?? null, catalogueProgrammesId: dto.catalogueProgrammesId ?? null };
}

export function versEclosion(dto: EclosionDto): Eclosion {
  return { ...dto, agentId: dto.agentId ?? null, fin: dto.fin ?? null };
}

function versCas(dto: CasRattacheDto): CasRattache {
  return { ...dto, patientId: dto.patientId ?? null, installationId: dto.installationId ?? null, debut: dto.debut ?? null };
}

/** Une clôture n'est affichée que complète (auteur et moment), comme l'impose la base. */
export function versDetail(dto: DetailEclosionDto): DetailEclosion {
  return { eclosion: versEclosion(dto.eclosion), ouvertePar: dto.ouvertePar, ouverteLe: dto.ouverteLe, mesures: dto.mesures,
    cas: dto.cas.map(versCas), courbe: dto.courbe, reprisDe: dto.reprisDe ?? null,
    cloture: dto.clotureePar != null && dto.clotureeLe != null ? { par: dto.clotureePar, le: dto.clotureeLe } : null };
}

export function versCandidat(dto: CasDto): CasCandidat {
  return { id: dto.id, programmeId: dto.programmeId, installationId: dto.installationId ?? null, debut: dto.debut };
}

/** Un choix vide n'est pas transmis : l'API le refuse sur son champ (ou l'ignore s'il est facultatif). */
export function sansVides(nouvelle: NouvelleEclosion): Readonly<Record<string, unknown>> {
  return Object.fromEntries(Object.entries(nouvelle).filter(([, valeur]) => valeur !== ""));
}
