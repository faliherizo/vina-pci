import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { FichierTelecharge } from "../../../commun/domaine/modele/FichierTelecharge";
import type { AnalytiqueGateway } from "../../application/port/AnalytiqueGateway";
import type {
  ComparaisonCourbes, Courbe, DemandeComparaisonCourbes, DemandeCourbe, DemandeExportCas, DemandeResultat, DemandeVentilation, Exercice, Indicateur, InstallationAnalytique,
  NouvelIndicateur, ParametresAnalytique, PeriodeFinanciere, ResultatIndicateur, ResultatVentile, SaisieExercice, SaisieFormule,
  VentilationParPeriode,
} from "../../domaine/modele/Analytique";
import type {
  ComparaisonCourbesDto, CourbeDto, ExerciceDto, IdentifiantCreeDto, IndicateurDto, InstallationDto, ParametresAnalytiqueDto, PeriodeFinanciereDto,
  ResultatIndicateurDto, ResultatVentileDto, TranchesAgeDto, VentilationParPeriodeDto,
} from "../dto/AnalytiqueDto";
import {
  versComparaison, versCourbe, versFormuleDemande, versIndicateur, versResultat, versResultatVentile, versVentilationParPeriode,
} from "../mappeur/mappeurAnalytique";

const RACINE = "/api/v1/analytique";
const INDICATEURS = `${RACINE}/indicateurs`;
const EXERCICES = `${RACINE}/exercices`;
const TRANCHES_AGE = `${RACINE}/tranches-age`;

/** Paramètres de requête saisis seulement : un champ vide est omis et refusé par champ par l'API. */
function requete(valeurs: Readonly<Record<string, string>>): string {
  return new URLSearchParams(Object.entries(valeurs).filter(([, valeur]) => valeur !== "")).toString();
}

function resultat(demande: DemandeResultat): string {
  return `${INDICATEURS}/${encodeURIComponent(demande.indicateurId)}/resultat`;
}

function periode(demande: DemandeResultat): Record<string, string> {
  return { installationId: demande.installationId, debut: demande.debut, fin: demande.fin };
}

export class AnalytiqueGatewayHttp implements AnalytiqueGateway {
  constructor(private readonly http: ClientHttp) {}

  async listerIndicateurs(): Promise<readonly Indicateur[]> {
    return (await this.http.lire<readonly IndicateurDto[]>(INDICATEURS)).map(versIndicateur);
  }

  async creer(nouvel: NouvelIndicateur): Promise<string> {
    const libelles = Object.fromEntries(Object.entries({ "fr-CA": nouvel.libelleFr, "en-CA": nouvel.libelleEn })
      .filter(([, libelle]) => libelle.trim() !== ""));
    const corps = { ...(nouvel.code === "" ? {} : { code: nouvel.code }), libelles, formule: versFormuleDemande(nouvel.formule) };
    return (await this.http.envoyer<IdentifiantCreeDto>(INDICATEURS, corps)).id;
  }

  async reviser(indicateur: string, formule: SaisieFormule): Promise<void> {
    await this.http.envoyer<unknown>(`${INDICATEURS}/${encodeURIComponent(indicateur)}/revision`, versFormuleDemande(formule));
  }

  async calculer(demande: DemandeResultat): Promise<ResultatIndicateur> {
    return versResultat(await this.http.lire<ResultatIndicateurDto>(`${resultat(demande)}?${requete(periode(demande))}`));
  }

  exporterResultat(demande: DemandeResultat, format: string): Promise<FichierTelecharge> {
    return this.http.telecharger(`${resultat(demande)}/export?${requete({ ...periode(demande), format })}`);
  }

  async calculerCourbe(demande: DemandeCourbe): Promise<Courbe> {
    return versCourbe(await this.http.lire<CourbeDto>(`${RACINE}/courbe?${requete({ ...demande })}`));
  }

  /** Installations en paramètre répété (`installationId`) ; un champ vide est omis et refusé par champ par l'API. */
  async comparerCourbes(demande: DemandeComparaisonCourbes): Promise<ComparaisonCourbes> {
    const { installations, ...champs } = demande;
    const parametres = new URLSearchParams(requete({ ...champs }));
    for (const installation of installations) parametres.append("installationId", installation);
    return versComparaison(await this.http.lire<ComparaisonCourbesDto>(`${RACINE}/courbe/comparaison?${parametres.toString()}`));
  }

  exporterCas(demande: DemandeExportCas): Promise<FichierTelecharge> {
    const { nominatif, ...champs } = demande;
    return this.http.telecharger(`${RACINE}/exports/cas`, { ...Object.fromEntries(Object.entries(champs).filter(([, valeur]) => valeur !== "")),
      nominatif });
  }

  lireParametres(): Promise<ParametresAnalytique> {
    return this.http.lire<ParametresAnalytiqueDto>(`${RACINE}/parametres`);
  }

  async listerInstallations(): Promise<readonly InstallationAnalytique[]> {
    const installations = await this.http.lire<readonly InstallationDto[]>("/api/v1/installations");
    return installations.filter((installation) => installation.estActive)
      .map((installation) => ({ id: installation.id, code: installation.code, nom: installation.nom }));
  }

  async ventiler(demande: DemandeVentilation): Promise<ResultatVentile> {
    const parametres = demande.axe === "PERIODE_FINANCIERE"
      ? { installationId: demande.installationId, axe: demande.axe, exerciceId: demande.exerciceId }
      : { ...periode(demande), axe: demande.axe };
    return versResultatVentile(await this.http.lire<ResultatVentileDto>(`${resultat(demande)}/ventilation?${requete(parametres)}`));
  }

  async ventilerParPeriode(demande: DemandeVentilation): Promise<VentilationParPeriode> {
    const parametres = { installationId: demande.installationId, axe: demande.axe, exerciceId: demande.exerciceId };
    return versVentilationParPeriode(await this.http.lire<VentilationParPeriodeDto>(
      `${resultat(demande)}/ventilation/periodes?${requete(parametres)}`));
  }

  listerExercices(): Promise<readonly Exercice[]> {
    return this.http.lire<readonly ExerciceDto[]>(EXERCICES);
  }

  async definirExercice(saisie: SaisieExercice): Promise<string> {
    const periodes = saisie.periodes.map((bornes) => Object.fromEntries(Object.entries(bornes).filter(([, valeur]) => valeur !== "")));
    return (await this.http.envoyer<IdentifiantCreeDto>(EXERCICES, { ...(saisie.nom === "" ? {} : { nom: saisie.nom }), periodes })).id;
  }

  genererPeriodes(strategie: string, debut: string): Promise<readonly PeriodeFinanciere[]> {
    return this.http.lire<readonly PeriodeFinanciereDto[]>(`${EXERCICES}/generation?${requete({ strategie, debut })}`);
  }

  async lireTranchesAge(): Promise<readonly number[]> {
    return (await this.http.lire<TranchesAgeDto>(TRANCHES_AGE)).bornes;
  }

  async definirTranchesAge(bornes: readonly number[]): Promise<void> {
    await this.http.envoyer<unknown>(TRANCHES_AGE, { bornes });
  }
}
