import type { AnalytiqueGateway } from "../analytique/application/port/AnalytiqueGateway";
import type {
  Courbe, DemandeCourbe, DemandeExportCas, DemandeResultat, Indicateur, InstallationAnalytique, NomDenominateur, NouvelIndicateur,
  ParametresAnalytique, ResultatIndicateur, SaisieFormule,
} from "../analytique/domaine/modele/Analytique";
import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import type { FichierTelecharge } from "../commun/domaine/modele/FichierTelecharge";

export const PARAMETRES_ANALYTIQUE_VIDES: ParametresAnalytique = { programmes: [], etats: [], typesExposition: [] };

function refus(champ: string, code: string): Promise<never> {
  return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ, code }]));
}

function formule(saisie: SaisieFormule): Indicateur["formule"] {
  return { programmeId: saisie.programmeId, etats: saisie.etats, denominateur: saisie.denominateur as NomDenominateur,
    typeExpositionId: saisie.typeExpositionId === "" ? null : saisie.typeExpositionId, multiplicateur: Number(saisie.multiplicateur) };
}

/** Doublure en mémoire : mêmes refus par champ que l'API, résultat et courbe fixés par le test, exports mémorisés. */
export class AnalytiqueMemoire implements AnalytiqueGateway {
  indicateurs: Indicateur[] = [];
  installations: InstallationAnalytique[] = [];
  resultat: Omit<ResultatIndicateur, "indicateur" | "installationId" | "debut" | "fin"> = { numerateur: 0, denominateur: 0, valeur: null };
  courbe: Courbe = { programmeId: "", granularite: "JOUR", points: [], ventilation: [] };
  readonly exports: (DemandeExportCas | { readonly demande: DemandeResultat; readonly format: string })[] = [];
  private compteur = 0;

  constructor(public parametres: ParametresAnalytique = PARAMETRES_ANALYTIQUE_VIDES) {}

  listerIndicateurs(): Promise<readonly Indicateur[]> {
    return Promise.resolve([...this.indicateurs]);
  }

  creer(nouvel: NouvelIndicateur): Promise<string> {
    if (nouvel.code === "") return refus("code", "analytique.indicateur.code-invalide");
    if (nouvel.formule.programmeId === "") return refus("programmeId", "analytique.formule.programme-inconnu");
    this.compteur += 1;
    const id = `ind-${String(this.compteur)}`;
    this.indicateurs = [...this.indicateurs, { id, code: nouvel.code, libelles: { "fr-CA": nouvel.libelleFr }, formule: formule(nouvel.formule),
      version: 1 }];
    return Promise.resolve(id);
  }

  reviser(indicateur: string, saisie: SaisieFormule): Promise<void> {
    if (saisie.denominateur === "") return refus("denominateur", "analytique.formule.denominateur-inconnu");
    this.indicateurs = this.indicateurs.map((candidat) => (candidat.id === indicateur
      ? { ...candidat, formule: formule(saisie), version: candidat.version + 1 } : candidat));
    return Promise.resolve();
  }

  calculer(demande: DemandeResultat): Promise<ResultatIndicateur> {
    if (demande.installationId === "") return refus("installationId", "analytique.installation.requise");
    const indicateur = this.indicateurs.find((candidat) => candidat.id === demande.indicateurId);
    if (indicateur === undefined) return Promise.reject(new ErreurApi(404, "analytique.indicateur.introuvable"));
    return Promise.resolve({ ...this.resultat, indicateur, installationId: demande.installationId, debut: demande.debut, fin: demande.fin });
  }

  exporterResultat(demande: DemandeResultat, format: string): Promise<FichierTelecharge> {
    this.exports.push({ demande, format });
    return Promise.resolve({ nom: `indicateur.${format.toLowerCase()}`, contenu: new Blob(["resultat"]) });
  }

  calculerCourbe(demande: DemandeCourbe): Promise<Courbe> {
    if (demande.programmeId === "") return refus("programmeId", "analytique.courbe.programme-requis");
    return Promise.resolve(this.courbe);
  }

  exporterCas(demande: DemandeExportCas): Promise<FichierTelecharge> {
    if (demande.nominatif && demande.motif.trim() === "") return refus("motif", "analytique.export.motif-requis");
    this.exports.push(demande);
    return Promise.resolve({ nom: `cas.${demande.format.toLowerCase()}`, contenu: new Blob(["cas"]) });
  }

  lireParametres(): Promise<ParametresAnalytique> {
    return Promise.resolve(this.parametres);
  }

  listerInstallations(): Promise<readonly InstallationAnalytique[]> {
    return Promise.resolve([...this.installations]);
  }
}
