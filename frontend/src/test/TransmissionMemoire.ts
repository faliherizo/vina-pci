import type { TransmissionGateway } from "../transmission/application/port/TransmissionGateway";
import type { Designation, PageTransmissions, ReferentielDesignation, Transmission } from "../transmission/domaine/modele/Transmission";
import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";

const REFUS = new ErreurApi(403, "commun.securite.acces-refuse", []);

/** Doublure des transmissions : valeurs, désignation et file fixées par le test ; mêmes refus par champ que l'API. */
export class TransmissionMemoire implements TransmissionGateway {
  referentiel: ReferentielDesignation = { etats: [], programmes: [] };
  designation: Designation = { etatDeclencheur: null, programmes: [], portagesVersAdmission: false };
  file: Transmission[] = [];
  /** Simule un utilisateur sans la permission transmission.administrer. */
  estRefuse = false;

  lireReferentiel(): Promise<ReferentielDesignation> {
    return Promise.resolve(this.referentiel);
  }

  lireDesignation(): Promise<Designation> {
    if (this.estRefuse) return Promise.reject(REFUS);
    return Promise.resolve(this.designation);
  }

  definirDesignation(designation: Designation): Promise<void> {
    const connues = [...this.referentiel.etats, ...this.referentiel.programmes].map((valeur) => valeur.id);
    const erreurs = [{ champ: "etatDeclencheur", valeurs: designation.etatDeclencheur === null ? [] : [designation.etatDeclencheur] },
      { champ: "programmes", valeurs: designation.programmes }].filter((champ) => champ.valeurs.some((valeur) => !connues.includes(valeur)))
      .map((champ) => ({ champ: champ.champ, code: "transmission.valeur-invalide" }));
    if (erreurs.length > 0) return Promise.reject(new ErreurApi(400, "commun.validation.invalide", erreurs));
    this.designation = designation;
    return Promise.resolve();
  }

  listerTransmissions(page: number): Promise<PageTransmissions> {
    if (this.estRefuse) return Promise.reject(REFUS);
    return Promise.resolve({ elements: this.file.slice((page - 1) * 20, page * 20), page, totalPages: Math.ceil(this.file.length / 20),
      total: this.file.length });
  }
}
