import type { AlerteGateway } from "../alerte/application/port/AlerteGateway";
import type {
  Alerte, Contact, DesignationAlerte, InstallationAlerte, LeveePortage, NouveauPortage, Page, ParametresAlerte, Portage,
  RechercheContacts, SuiviContacts,
} from "../alerte/domaine/modele/Alerte";
import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";

export const PARAMETRES_ALERTE_VIDES: ParametresAlerte = { catalogueAgentsId: null, catalogueMotifsFinId: null, catalogues: [],
  agents: [], motifsFin: [] };

function refus(erreurs: readonly { readonly champ: string; readonly code: string }[]): Promise<never> {
  return Promise.reject(new ErreurApi(400, "commun.validation.invalide", erreurs));
}

/** Doublure en mémoire : mêmes refus que l'API (400 par champ vide, 422 déjà accusée ou levée). */
export class AlerteMemoire implements AlerteGateway {
  alertes: Alerte[] = [];
  portages: Portage[] = [];
  installations: InstallationAlerte[] = [];
  contacts: Contact[] = [];
  readonly recherches: RechercheContacts[] = [];
  private compteur = 0;

  constructor(public parametres: ParametresAlerte = PARAMETRES_ALERTE_VIDES) {}

  listerAlertes(page: number, enAttente: boolean): Promise<Page<Alerte>> {
    const retenues = this.alertes.filter((alerte) => !enAttente || alerte.accuse === null);
    return Promise.resolve({ elements: retenues, page, totalPages: 1, total: retenues.length });
  }

  accuser(id: string): Promise<void> {
    if (this.alertes.some((alerte) => alerte.id === id && alerte.accuse !== null)) {
      return Promise.reject(new ErreurApi(422, "alerte.deja-accusee"));
    }
    this.alertes = this.alertes.map((alerte) => (alerte.id === id ? { ...alerte, accuse: { par: "moi", le: "2026-11-11T15:00:00Z" } }
      : alerte));
    return Promise.resolve();
  }

  listerPortages(_patient: string, page: number): Promise<Page<Portage>> {
    return Promise.resolve({ elements: [...this.portages], page, totalPages: 1, total: this.portages.length });
  }

  declarerPortage(patient: string, nouveau: NouveauPortage): Promise<string> {
    const erreurs = [...(nouveau.agentId === "" ? [{ champ: "agentId", code: "alerte.portage.agent-requis" }] : []),
      ...(nouveau.debut === "" ? [{ champ: "debut", code: "alerte.portage.debut-requis" }] : [])];
    if (erreurs.length > 0) return refus(erreurs);
    this.compteur += 1;
    const id = `po-${String(this.compteur)}`;
    this.portages.push({ id, patientId: patient, ...nouveau, casId: null, declarePar: "moi", levee: null, origine: null });
    return Promise.resolve(id);
  }

  leverPortage(_patient: string, portage: string, levee: LeveePortage): Promise<void> {
    if (levee.fin === "" || levee.motifFinId === "") return refus([{ champ: "motifFinId", code: "alerte.portage.motif-requis" }]);
    this.portages = this.portages.map((candidat) => (candidat.id === portage ? { ...candidat, levee } : candidat));
    return Promise.resolve();
  }

  lireParametres(): Promise<ParametresAlerte> {
    return Promise.resolve(this.parametres);
  }

  designer(designation: DesignationAlerte): Promise<void> {
    this.parametres = { ...this.parametres, ...designation };
    return Promise.resolve();
  }

  listerInstallations(): Promise<readonly InstallationAlerte[]> {
    return Promise.resolve([...this.installations]);
  }

  rechercherContacts(_patient: string, recherche: RechercheContacts): Promise<readonly Contact[]> {
    this.recherches.push(recherche);
    if (recherche.debut === "" || recherche.fin === "") return refus([{ champ: "periode", code: "alerte.contacts.periode-invalide" }]);
    return Promise.resolve(this.contacts);
  }

  mettreSousSuivi(suivi: SuiviContacts): Promise<number> {
    if (suivi.agentId === "") return refus([{ champ: "agentId", code: "alerte.portage.agent-requis" }]);
    const suivis = new Set(suivi.patients);
    this.contacts = this.contacts.map((contact) => (suivis.has(contact.patientId) ? { ...contact, estSuivi: true } : contact));
    return Promise.resolve(suivi.patients.length);
  }
}
