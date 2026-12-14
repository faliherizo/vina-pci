import type { TransmissionGateway } from "../transmission/application/port/TransmissionGateway";
import type { Designation, FiltreFile, PageTransmissions, ReferentielDesignation, Transmission } from "../transmission/domaine/modele/Transmission";
import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";

const REFUS = new ErreurApi(403, "commun.securite.acces-refuse", []);

/** Doublure des transmissions : valeurs, désignation et file fixées par le test ; mêmes refus par champ que l'API. */
export class TransmissionMemoire implements TransmissionGateway {
  referentiel: ReferentielDesignation = { etats: [], programmes: [] };
  designation: Designation = { etatDeclencheur: null, programmes: [], portagesVersAdmission: false, declarationsManuelles: false };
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

  listerTransmissions(page: number, filtre: FiltreFile = {}): Promise<PageTransmissions> {
    if (this.estRefuse) return Promise.reject(REFUS);
    const retenues = this.file.filter((transmission) => (filtre.statut === undefined || transmission.statut === filtre.statut)
      && (filtre.destination === undefined || transmission.destination === filtre.destination));
    return Promise.resolve({ elements: retenues.slice((page - 1) * 20, page * 20), page, totalPages: Math.ceil(retenues.length / 20),
      total: retenues.length });
  }

  /** Mêmes règles que l'API : seule une déclaration SI-SPIN à saisir ou en exception se marque saisie (409 sinon). */
  saisir(transmission: string): Promise<void> {
    const visee = this.file.find((candidate) => candidate.id === transmission);
    if (visee === undefined) return Promise.reject(new ErreurApi(404, "transmission.introuvable", []));
    if (visee.destination !== "SI_SPIN" || !["A_SAISIR", "EXCEPTION"].includes(visee.statut)) {
      return Promise.reject(new ErreurApi(409, "transmission.saisie-impossible", []));
    }
    this.file = this.file.map((candidate) => candidate.id === transmission ? { ...candidate, statut: "SAISIE_MANUELLE" } : candidate);
    return Promise.resolve();
  }
}
