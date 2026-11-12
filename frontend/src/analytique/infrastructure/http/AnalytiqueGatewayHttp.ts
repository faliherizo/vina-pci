import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { FichierTelecharge } from "../../../commun/domaine/modele/FichierTelecharge";
import type { AnalytiqueGateway } from "../../application/port/AnalytiqueGateway";
import type {
  Courbe, DemandeCourbe, DemandeExportCas, DemandeResultat, Indicateur, InstallationAnalytique, NouvelIndicateur, ParametresAnalytique,
  ResultatIndicateur, SaisieFormule,
} from "../../domaine/modele/Analytique";
import type { CourbeDto, IdentifiantCreeDto, IndicateurDto, InstallationDto, ParametresAnalytiqueDto, ResultatIndicateurDto } from "../dto/AnalytiqueDto";
import { versCourbe, versFormuleDemande, versIndicateur, versResultat } from "../mappeur/mappeurAnalytique";

const RACINE = "/api/v1/analytique";
const INDICATEURS = `${RACINE}/indicateurs`;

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
}
