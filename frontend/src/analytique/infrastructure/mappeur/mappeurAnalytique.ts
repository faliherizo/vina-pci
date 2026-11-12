import type { Courbe, Indicateur, NomDenominateur, ResultatIndicateur, SaisieFormule, Granularite } from "../../domaine/modele/Analytique";
import type { CourbeDto, IndicateurDto, ResultatIndicateurDto } from "../dto/AnalytiqueDto";

export function versIndicateur(dto: IndicateurDto): Indicateur {
  return { id: dto.id, code: dto.code, libelles: dto.libelles, version: dto.version, formule: { programmeId: dto.programmeId,
    etats: dto.etats, denominateur: dto.denominateur as NomDenominateur, typeExpositionId: dto.typeExpositionId ?? null,
    multiplicateur: dto.multiplicateur } };
}

export function versResultat(dto: ResultatIndicateurDto): ResultatIndicateur {
  return { indicateur: versIndicateur(dto.indicateur), installationId: dto.installationId, debut: dto.debut, fin: dto.fin,
    numerateur: dto.numerateur, denominateur: dto.denominateur, valeur: dto.valeur ?? null };
}

export function versCourbe(dto: CourbeDto): Courbe {
  return { programmeId: dto.programmeId, granularite: dto.granularite as Granularite, points: dto.points, ventilation: dto.ventilation };
}

/** Formule envoyée à l'API : un champ vide est omis (refusé par champ), le multiplicateur saisi est converti en nombre. */
export function versFormuleDemande(saisie: SaisieFormule): Record<string, unknown> {
  const multiplicateur = Number.parseInt(saisie.multiplicateur, 10);
  return Object.fromEntries(Object.entries({ programmeId: saisie.programmeId, etats: saisie.etats, denominateur: saisie.denominateur,
    typeExpositionId: saisie.typeExpositionId, multiplicateur: Number.isNaN(multiplicateur) ? "" : multiplicateur })
    .filter(([, valeur]) => valeur !== ""));
}
