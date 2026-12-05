import type { ExpositionGateway } from "../exposition/application/port/ExpositionGateway";
import type {
  DemandeDenominateurs, Denombrement, Denominateurs, Exposition, InstallationExposition, NouvelleExposition, Page, ParametresExposition,
} from "../exposition/domaine/modele/Exposition";
import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";

export const PARAMETRES_EXPOSITION_VIDES: ParametresExposition = { catalogueTypesId: null, catalogues: [], types: [], denombrements: [],
  catalogueChirurgiensId: null, chirurgiens: [] };

function refus(champ: string, code: string): Promise<never> {
  return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ, code }]));
}

/** Doublure en mémoire : mêmes refus que l'API (400 par champ vide ou chirurgien hors du catalogue, 422 déjà retirée). */
export class ExpositionMemoire implements ExpositionGateway {
  expositions: Exposition[] = [];
  installations: InstallationExposition[] = [];
  denominateurs: Denominateurs = { patientsJours: 0, valeurs: [] };
  private compteur = 0;

  constructor(public parametres: ParametresExposition = PARAMETRES_EXPOSITION_VIDES) {}

  listerExpositions(_patient: string, page: number): Promise<Page<Exposition>> {
    return Promise.resolve({ elements: [...this.expositions], page, totalPages: 1 });
  }

  declarer(patient: string, nouvelle: NouvelleExposition): Promise<string> {
    if (nouvelle.typeId === "") return refus("typeId", "exposition.type-requis");
    const chirurgien = this.parametres.chirurgiens.find((valeur) => valeur.id === nouvelle.chirurgienId && valeur.estEnVigueur);
    if (nouvelle.chirurgienId !== "" && chirurgien === undefined) return refus("chirurgienId", "exposition.chirurgien-inconnu");
    this.compteur += 1;
    const id = `x-${String(this.compteur)}`;
    this.expositions = [...this.expositions, { id, patientId: patient, typeId: nouvelle.typeId, installationId: nouvelle.installationId, debut: nouvelle.debut,
      fin: null, provenance: "SAISIE", declarePar: "moi", precisions: { chirurgienCode: chirurgien?.code ?? null,
        chirurgienNom: chirurgien?.libelles["fr-CA"] ?? null, typeChirurgie: nouvelle.typeChirurgie || null } }];
    return Promise.resolve(id);
  }

  retirer(_patient: string, exposition: string, fin: string): Promise<void> {
    if (fin === "") return refus("fin", "exposition.fin-requise");
    if (this.expositions.some((candidate) => candidate.id === exposition && candidate.fin !== null)) {
      return Promise.reject(new ErreurApi(422, "exposition.deja-retiree"));
    }
    this.expositions = this.expositions.map((candidate) => (candidate.id === exposition ? { ...candidate, fin } : candidate));
    return Promise.resolve();
  }

  calculerDenominateurs(demande: DemandeDenominateurs): Promise<Denominateurs> {
    if (demande.debut === "") return refus("debut", "exposition.periode.debut-requis");
    return Promise.resolve(this.denominateurs);
  }

  lireParametres(): Promise<ParametresExposition> {
    return Promise.resolve(this.parametres);
  }

  designer(catalogueTypesId: string | null): Promise<void> {
    this.parametres = { ...this.parametres, catalogueTypesId, denombrements: catalogueTypesId === this.parametres.catalogueTypesId
      ? this.parametres.denombrements : [] };
    return Promise.resolve();
  }

  designerChirurgiens(catalogueChirurgiensId: string | null): Promise<void> {
    this.parametres = { ...this.parametres, catalogueChirurgiensId };
    return Promise.resolve();
  }

  definirDenombrements(denombrements: readonly Denombrement[]): Promise<void> {
    this.parametres = { ...this.parametres, denombrements };
    return Promise.resolve();
  }

  listerInstallations(): Promise<readonly InstallationExposition[]> {
    return Promise.resolve([...this.installations]);
  }
}
