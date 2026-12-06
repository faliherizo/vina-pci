import type { EclosionGateway } from "../eclosion/application/port/EclosionGateway";
import { TAILLE_PAGE } from "../commun/domaine/regle/pagination";
import type {
  CasCandidat, DesignationEclosion, DetailEclosion, Eclosion, InstallationEclosion, NouvelleEclosion, Page, ParametresEclosion,
  Perimetre, Rattachement, RegleSignal, Signal,
} from "../eclosion/domaine/modele/Eclosion";
import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";

export const PARAMETRES_ECLOSION_VIDES: ParametresEclosion = { catalogueCategoriesId: null, catalogueAgentsId: null,
  catalogueMesuresId: null, catalogueProgrammesId: null, catalogues: [], categories: [], agents: [], mesures: [], programmes: [],
  regles: [] };

function page<T>(elements: readonly T[], numero: number): Page<T> {
  return { elements: elements.slice((numero - 1) * TAILLE_PAGE, numero * TAILLE_PAGE), page: numero,
    totalPages: Math.max(1, Math.ceil(elements.length / TAILLE_PAGE)), total: elements.length };
}

function refus(champ: string, code: string): Promise<never> {
  return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ, code }]));
}

/** Doublure en mémoire : mêmes refus que l'API (400 par champ, 409 numéro, 422 clôture antérieure ou déjà rattaché). */
export class EclosionMemoire implements EclosionGateway {
  fiches: DetailEclosion[] = [];
  signaux: Signal[] = [];
  installations: InstallationEclosion[] = [];
  candidats: CasCandidat[] = [];
  private compteur = 0;

  constructor(public parametres: ParametresEclosion = PARAMETRES_ECLOSION_VIDES) {}

  listerEclosions(numero: number, ouvertes: boolean): Promise<Page<Eclosion>> {
    return Promise.resolve(page(this.fiches.map((fiche) => fiche.eclosion).filter((eclosion) => !ouvertes || eclosion.fin === null),
      numero));
  }

  lireEclosion(id: string): Promise<DetailEclosion> {
    const fiche = this.fiches.find((candidate) => candidate.eclosion.id === id);
    return fiche === undefined ? Promise.reject(new ErreurApi(404, "eclosion.introuvable")) : Promise.resolve(fiche);
  }

  ouvrir(nouvelle: NouvelleEclosion): Promise<string> {
    if (nouvelle.numero === "") return refus("numero", "eclosion.numero-requis");
    if (this.fiches.some((fiche) => fiche.eclosion.numero === nouvelle.numero)) {
      return Promise.reject(new ErreurApi(409, "eclosion.numero.deja-utilise"));
    }
    this.compteur += 1;
    const id = `e-${String(this.compteur)}`;
    this.fiches.push({ eclosion: { id, numero: nouvelle.numero, categorieId: nouvelle.categorieId,
      agentId: nouvelle.agentId === "" ? null : nouvelle.agentId, debut: nouvelle.debut, fin: null, lieux: nouvelle.lieux, nombreCas: 0 },
    ouvertePar: "moi", ouverteLe: "2026-03-12T10:00:00Z", mesures: nouvelle.mesures, cas: [], cloture: null, courbe: [], reprisDe: null });
    return Promise.resolve(id);
  }

  ajuster(id: string, perimetre: Perimetre): Promise<void> {
    if (perimetre.lieux.length === 0) return refus("lieux", "eclosion.lieux-requis");
    return this.modifier(id, (fiche) => ({ ...fiche, mesures: perimetre.mesures, eclosion: { ...fiche.eclosion, lieux: perimetre.lieux } }));
  }

  rattacher(id: string, rattachement: Rattachement): Promise<void> {
    if (rattachement.justification === "") return refus("justification", "eclosion.justification-requise");
    const candidat = this.candidats.find((cas) => cas.id === rattachement.casId);
    return this.modifier(id, (fiche) => ({ ...fiche, eclosion: { ...fiche.eclosion, nombreCas: fiche.eclosion.nombreCas + 1 },
      cas: [...fiche.cas, { casId: rattachement.casId, patientId: "p-1", installationId: candidat?.installationId ?? null,
        debut: candidat?.debut ?? null, justification: rattachement.justification, rattachePar: "moi", rattacheLe: "2026-03-12T10:00:00Z" }] }));
  }

  cloturer(id: string, fin: string): Promise<void> {
    if (fin === "") return refus("fin", "eclosion.cloture.fin-requise");
    const fiche = this.fiches.find((candidate) => candidate.eclosion.id === id);
    if (fiche?.cas.some((cas) => cas.debut !== null && cas.debut > fin) === true) {
      return Promise.reject(new ErreurApi(422, "eclosion.cloture.anterieure-dernier-cas"));
    }
    return this.modifier(id, (actuelle) => ({ ...actuelle, eclosion: { ...actuelle.eclosion, fin },
      cloture: { par: "moi", le: "2026-03-12T10:00:00Z" } }));
  }

  listerSignaux(): Promise<readonly Signal[]> {
    return Promise.resolve([...this.signaux]);
  }

  lireParametres(): Promise<ParametresEclosion> {
    return Promise.resolve(this.parametres);
  }

  designer(designation: DesignationEclosion): Promise<void> {
    this.parametres = { ...this.parametres, ...designation };
    return Promise.resolve();
  }

  definirRegles(regles: readonly RegleSignal[]): Promise<void> {
    if (regles.some((regle) => regle.seuil < 2)) return refus("regles", "eclosion.signal.seuil-invalide");
    this.parametres = { ...this.parametres, regles };
    return Promise.resolve();
  }

  listerInstallations(): Promise<readonly InstallationEclosion[]> {
    return Promise.resolve([...this.installations]);
  }

  listerCas(numero: number): Promise<Page<CasCandidat>> {
    return Promise.resolve(page(this.candidats, numero));
  }

  private modifier(id: string, transformation: (fiche: DetailEclosion) => DetailEclosion): Promise<void> {
    if (!this.fiches.some((fiche) => fiche.eclosion.id === id)) return Promise.reject(new ErreurApi(404, "eclosion.introuvable"));
    this.fiches = this.fiches.map((fiche) => (fiche.eclosion.id === id ? transformation(fiche) : fiche));
    return Promise.resolve();
  }
}
