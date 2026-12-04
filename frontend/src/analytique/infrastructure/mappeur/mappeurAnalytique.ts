import type {
  AxeVentilation, ComparaisonCourbes, Courbe, ModeComparaisonServeur, Indicateur, LigneVentilee, NomDenominateur, ResultatIndicateur, ResultatVentile, SaisieFormule, Granularite,
  VentilationParPeriode,
} from "../../domaine/modele/Analytique";
import type {
  ComparaisonCourbesDto, CourbeDto, IndicateurDto, LigneVentileeDto, ResultatIndicateurDto, ResultatVentileDto, VentilationParPeriodeDto,
} from "../dto/AnalytiqueDto";

export function versIndicateur(dto: IndicateurDto): Indicateur {
  return { id: dto.id, code: dto.code, libelles: dto.libelles, version: dto.version, formule: { programmeId: dto.programmeId,
    etats: dto.etats, denominateur: dto.denominateur as NomDenominateur, typeExpositionId: dto.typeExpositionId ?? null,
    multiplicateur: dto.multiplicateur } };
}

export function versResultat(dto: ResultatIndicateurDto): ResultatIndicateur {
  return { indicateur: versIndicateur(dto.indicateur), installationId: dto.installationId ?? null, debut: dto.debut, fin: dto.fin,
    numerateur: dto.numerateur, denominateur: dto.denominateur, valeur: dto.valeur ?? null };
}

export function versCourbe(dto: CourbeDto): Courbe {
  return { programmeId: dto.programmeId, granularite: dto.granularite as Granularite, points: dto.points, ventilation: dto.ventilation };
}

export function versComparaison(dto: ComparaisonCourbesDto): ComparaisonCourbes {
  return { programmeId: dto.programmeId, mode: dto.mode as ModeComparaisonServeur, granularite: dto.granularite as Granularite,
    series: dto.series.map((serie) => ({ installationId: serie.installationId ?? null, debut: serie.debut, fin: serie.fin,
      points: serie.points })) };
}

/** Formule envoyée à l'API : un champ vide est omis (refusé par champ), le multiplicateur saisi est converti en nombre. */
export function versFormuleDemande(saisie: SaisieFormule): Record<string, unknown> {
  const multiplicateur = Number.parseInt(saisie.multiplicateur, 10);
  return Object.fromEntries(Object.entries({ programmeId: saisie.programmeId, etats: saisie.etats, denominateur: saisie.denominateur,
    typeExpositionId: saisie.typeExpositionId, multiplicateur: Number.isNaN(multiplicateur) ? "" : multiplicateur })
    .filter(([, valeur]) => valeur !== ""));
}

export function versLigneVentilee(dto: LigneVentileeDto): LigneVentilee {
  return { cle: dto.cle, code: dto.code, nom: dto.nom ?? null, libelles: dto.libelles ?? {}, periode: dto.periode ?? null,
    numerateur: dto.numerateur, denominateur: dto.denominateur, valeur: dto.valeur ?? null };
}

export function versResultatVentile(dto: ResultatVentileDto): ResultatVentile {
  return { global: versResultat(dto.global), axe: dto.axe as AxeVentilation, lignes: dto.lignes.map(versLigneVentilee),
    nonAttribues: dto.nonAttribues };
}

/** Ventilation croisée avec les périodes (ST-27). */
export function versVentilationParPeriode(dto: VentilationParPeriodeDto): VentilationParPeriode {
  return { exercice: versResultatVentile(dto.exercice), periodes: dto.periodes.map((colonne) => ({ periode: colonne.periode,
    ventilation: versResultatVentile(colonne.ventilation) })) };
}
