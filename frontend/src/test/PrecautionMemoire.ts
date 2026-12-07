import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import type { PrecautionGateway } from "../precaution/application/port/PrecautionGateway";
import type {
  DesignationPrecaution, InstallationGeree, LeveePrecaution, NouvellePrecaution, PagePrecautions, ParametresPrecaution, Precaution,
} from "../precaution/domaine/modele/Precaution";

export const PARAMETRES_VIDES: ParametresPrecaution = { catalogueTypesId: null, catalogueMotifsId: null,
  catalogueMotifsLeveeId: null, catalogues: [], types: [], motifs: [], motifsLevee: [] };

/** Doublure en mémoire : mêmes refus que l'API (400 par champ, 422 déjà levée) ; précautions paginées par deux. */
export class PrecautionMemoire implements PrecautionGateway {
  precautions: Precaution[] = [];
  private compteur = 0;

  constructor(public parametres: ParametresPrecaution = PARAMETRES_VIDES,
    private readonly installations: readonly InstallationGeree[] = []) {}

  lister(_patient: string, page: number): Promise<PagePrecautions> {
    return Promise.resolve({ elements: this.precautions.slice((page - 1) * 2, page * 2), page,
      totalPages: Math.ceil(this.precautions.length / 2) });
  }

  declarer(patient: string, nouvelle: NouvellePrecaution): Promise<string> {
    const erreurs = [
      ...(nouvelle.installationId === "" ? [{ champ: "installationId", code: "precaution.installation-requise" }] : []),
      ...(nouvelle.typeId === "" ? [{ champ: "typeId", code: "precaution.type-requis" }] : []),
      ...(nouvelle.motifId === "" ? [{ champ: "motifId", code: "precaution.motif-requis" }] : []),
      ...(nouvelle.debut === "" ? [{ champ: "debut", code: "precaution.debut-requis" }] : []),
    ];
    if (erreurs.length > 0) return Promise.reject(new ErreurApi(400, "commun.validation.invalide", erreurs));
    this.compteur += 1;
    const id = `p-${String(this.compteur)}`;
    this.precautions = [{ id, patientId: patient, installationId: nouvelle.installationId, typeId: nouvelle.typeId, motifId: nouvelle.motifId,
      debut: nouvelle.debut, levee: null, origine: null }, ...this.precautions];
    return Promise.resolve(id);
  }

  lever(_patient: string, precaution: string, levee: LeveePrecaution): Promise<void> {
    if (levee.motifLevee === "") {
      return Promise.reject(new ErreurApi(400, "commun.validation.invalide",
        [{ champ: "motifLevee", code: "precaution.motif-levee-requis" }]));
    }
    this.precautions = this.precautions.map((candidate) => (candidate.id === precaution
      ? { ...candidate, levee: { fin: levee.fin, motifLeveeId: levee.motifLevee } } : candidate));
    return Promise.resolve();
  }

  lireParametres(): Promise<ParametresPrecaution> {
    return Promise.resolve(this.parametres);
  }

  designer(designation: DesignationPrecaution): Promise<void> {
    this.parametres = { ...this.parametres, ...designation };
    return Promise.resolve();
  }

  listerInstallations(): Promise<readonly InstallationGeree[]> {
    return Promise.resolve(this.installations);
  }
}
