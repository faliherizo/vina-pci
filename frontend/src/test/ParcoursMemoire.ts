import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import type { ParcoursGateway } from "../parcours/application/port/ParcoursGateway";
import type { CriteresSejours, InstallationParcours, PageSejours, Sejour, SejourListe } from "../parcours/domaine/modele/Parcours";

/** Doublure en mémoire : séjours déjà libellés, par patient. */
export class ParcoursMemoire implements ParcoursGateway {
  liste: SejourListe[] = [];
  installations: InstallationParcours[] = [];
  readonly demandes: CriteresSejours[] = [];

  constructor(private readonly sejours: Readonly<Record<string, readonly Sejour[]>> = {}) {}

  listerSejoursInstallation(criteres: CriteresSejours): Promise<PageSejours> {
    this.demandes.push(criteres);
    if (criteres.dureeMin !== "" && criteres.dureeMax !== "" && Number(criteres.dureeMin) > Number(criteres.dureeMax)) {
      return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ: "duree", code: "parcours.sejours.duree-invalide" }]));
    }
    const retenus = this.liste.filter((sejour) => criteres.dureeMin === "" || sejour.dureeJours >= Number(criteres.dureeMin));
    return Promise.resolve({ elements: retenus.slice((criteres.page - 1) * 10, criteres.page * 10), page: criteres.page,
      totalPages: Math.max(1, Math.ceil(retenus.length / 10)), total: retenus.length });
  }

  listerInstallations(): Promise<readonly InstallationParcours[]> {
    return Promise.resolve(this.installations);
  }

  listerSejours(patient: string): Promise<readonly Sejour[]> {
    return Promise.resolve(this.sejours[patient] ?? []);
  }
}
