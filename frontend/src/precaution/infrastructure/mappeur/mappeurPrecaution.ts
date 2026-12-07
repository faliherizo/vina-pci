import { versOrigineReprise } from "../../../commun/infrastructure/mappeur/mappeurOrigineReprise";
import type {
  DesignationPrecaution, LeveePrecaution, NouvellePrecaution, ParametresPrecaution, Precaution,
} from "../../domaine/modele/Precaution";
import type { ParametresPrecautionDto, PrecautionDto } from "../dto/PrecautionDto";

export function versPrecaution(dto: PrecautionDto): Precaution {
  const { fin, motifLeveeId } = dto;
  return { id: dto.id, patientId: dto.patientId, installationId: dto.installationId, typeId: dto.typeId, motifId: dto.motifId, debut: dto.debut,
    levee: fin === undefined || fin === null || motifLeveeId === undefined || motifLeveeId === null ? null : { fin, motifLeveeId },
    origine: versOrigineReprise(dto.origine) };
}

export function versParametres(dto: ParametresPrecautionDto): ParametresPrecaution {
  return { catalogueTypesId: dto.catalogueTypesId ?? null, catalogueMotifsId: dto.catalogueMotifsId ?? null,
    catalogueMotifsLeveeId: dto.catalogueMotifsLeveeId ?? null, catalogues: dto.catalogues, types: dto.types, motifs: dto.motifs,
    motifsLevee: dto.motifsLevee };
}

/** Champ vide → absent : l'API répond alors 400 sur ce champ, avec un message qui dit quoi corriger. */
function present(valeur: string): string | undefined {
  return valeur === "" ? undefined : valeur;
}

/** Saisie `datetime-local` (AAAA-MM-JJTHH:MM) → instant local attendu par l'API (secondes à zéro). */
function moment(valeur: string): string | undefined {
  return valeur === "" ? undefined : `${valeur}:00`;
}

export function versDemandeDeclaration(nouvelle: NouvellePrecaution): Readonly<Record<string, string | undefined>> {
  return { installationId: present(nouvelle.installationId), typeId: present(nouvelle.typeId), motifId: present(nouvelle.motifId),
    debut: moment(nouvelle.debut) };
}

export function versDemandeLevee(levee: LeveePrecaution): Readonly<Record<string, string | undefined>> {
  return { fin: moment(levee.fin), motifLevee: present(levee.motifLevee) };
}

/** Un catalogue non désigné (`null`) n'est pas transmis : l'API retire alors sa désignation. */
export function versDemandeDesignation(designation: DesignationPrecaution): Readonly<Record<string, string>> {
  return Object.fromEntries(Object.entries(designation).filter((entree): entree is [string, string] => entree[1] !== null));
}
