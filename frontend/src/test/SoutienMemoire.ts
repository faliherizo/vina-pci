import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import type { BilletsPlateformeGateway } from "../soutien/application/port/BilletsPlateformeGateway";
import type { CaptureEcran } from "../soutien/application/port/CaptureEcran";
import type { SoutienGateway } from "../soutien/application/port/SoutienGateway";
import type { Billet, Capture, FiltresBillets, NouveauBillet, PageBillets, Priorite, ReponseEditeur, StatutFinal, SyntheseBillets }
  from "../soutien/domaine/modele/Billet";
import { PRIORITES } from "../soutien/domaine/modele/Billet";

const TAILLE = 20;
const MOMENT = "2026-12-09T15:00:00.000Z";
const introuvable = () => new ErreurApi(404, "soutien.billet-introuvable", []);

function page(billets: readonly Billet[], numero: number): PageBillets {
  return { elements: billets.slice((numero - 1) * TAILLE, numero * TAILLE), page: numero, taille: TAILLE, total: billets.length,
    totalPages: Math.ceil(billets.length / TAILLE) };
}

/** Billet d'exemple ouvert, sans message ; les tests en surchargent les champs utiles. */
export function billetExemple(surcharges: Partial<Billet> = {}): Billet {
  return { id: "b-1", titre: "La recherche ne répond plus", priorite: "P2", statut: "NOUVEAU", creeLe: MOMENT, echeance: "2026-12-10T15:00:00.000Z",
    estEnRetard: false, locataireCode: "cisss-outaouais", description: "Rien ne s'affiche.", ecran: "/patients", demandeur: "developpeur-local",
    echeancePriseEnCharge: "2026-12-10T15:00:00.000Z", echeanceResolution: "2026-12-11T15:00:00.000Z", prisEnChargeLe: null, resoluLe: null,
    aCapture: false, messages: [], consultationsCapture: [], ...surcharges };
}

/**
 * Doublure partagée du soutien : le demandeur et l'éditeur lisent les mêmes billets, avec les refus de l'API (billet fermé, transition
 * invalide, introuvable). Le demandeur voit `locataireCode: null`. La saisie est vérifiée par le client avant l'envoi ;
 * `refusSignalement` simule un refus du serveur.
 */
export class SoutienMemoire implements SoutienGateway, BilletsPlateformeGateway {
  billets: Billet[] = [];
  /** Dernier signalement reçu, tel que transmis. */
  dernierSignalement: NouveauBillet | null = null;
  /** Filtres de la dernière lecture de la file. */
  derniersFiltres: FiltresBillets | null = null;
  /** Simule un refus du serveur à la prochaine création. */
  refusSignalement: ErreurApi | null = null;
  lecturesCapture = 0;

  signaler(nouveau: NouveauBillet): Promise<string> {
    if (this.refusSignalement !== null) return Promise.reject(this.refusSignalement);
    this.dernierSignalement = nouveau;
    const id = `b-${String(this.billets.length + 1)}`;
    this.billets.push(billetExemple({ id, titre: nouveau.titre, description: nouveau.description, priorite: nouveau.priorite ?? "P4",
      ecran: nouveau.ecran, aCapture: nouveau.capture !== null }));
    return Promise.resolve(id);
  }

  mesBillets(numero: number): Promise<PageBillets> {
    return Promise.resolve(page(this.billets.map((billet) => ({ ...billet, locataireCode: null })), numero));
  }

  monBillet(id: string): Promise<Billet> {
    return this.trouver(id).then((billet) => ({ ...billet, locataireCode: null }));
  }

  repondreAuSoutien(id: string, texte: string): Promise<void> {
    return this.ajouter(id, { auteur: "DEMANDEUR", texte, envoyeLe: MOMENT },
      (statut) => (statut === "EN_ATTENTE_DEMANDEUR" || statut === "RESOLU" ? "PRIS_EN_CHARGE" : statut));
  }

  maCapture(id: string): Promise<string> {
    return this.capture(id);
  }

  file(filtres: FiltresBillets, numero: number): Promise<PageBillets> {
    this.derniersFiltres = filtres;
    const retenus = this.billets.filter((billet) => (filtres.priorite === null || billet.priorite === filtres.priorite)
      && (filtres.statut === null || billet.statut === filtres.statut) && (!filtres.ouverts || billet.statut !== "FERME"));
    return Promise.resolve(page([...retenus].sort((a, b) => a.echeance.localeCompare(b.echeance)), numero));
  }

  synthese(): Promise<SyntheseBillets> {
    const ouverts = this.billets.filter((billet) => billet.statut !== "FERME");
    const parPriorite = Object.fromEntries(PRIORITES.map((priorite) => [priorite, ouverts.filter((billet) => billet.priorite === priorite).length]));
    return Promise.resolve({ ouvertsParPriorite: parPriorite as Record<Priorite, number>,
      enRetard: ouverts.filter((billet) => billet.estEnRetard).length });
  }

  billet(id: string): Promise<Billet> {
    return this.trouver(id);
  }

  /** Chaque lecture est consignée, comme sur le serveur. */
  async capture(id: string): Promise<string> {
    const billet = await this.trouver(id);
    if (!billet.aCapture) throw new ErreurApi(404, "soutien.capture-absente", []);
    this.lecturesCapture += 1;
    this.remplacer({ ...billet, consultationsCapture: [...billet.consultationsCapture, { consulteeLe: MOMENT }] });
    return "data:image/png;base64,iVBORw0KGgo=";
  }

  repondreAuDemandeur(id: string, reponse: ReponseEditeur): Promise<void> {
    return this.ajouter(id, { auteur: "EDITEUR", texte: reponse.texte, envoyeLe: MOMENT },
      () => (reponse.attendreDemandeur ? "EN_ATTENTE_DEMANDEUR" : "PRIS_EN_CHARGE"));
  }

  async reclasser(id: string, priorite: Priorite): Promise<void> {
    this.remplacer({ ...(await this.trouver(id)), priorite });
  }

  async changerStatut(id: string, statut: StatutFinal): Promise<void> {
    const billet = await this.trouver(id);
    if (billet.statut === "FERME" || billet.statut === statut) throw new ErreurApi(409, "soutien.transition-invalide", []);
    this.remplacer({ ...billet, statut });
  }

  private trouver(id: string): Promise<Billet> {
    const billet = this.billets.find((candidat) => candidat.id === id);
    return billet === undefined ? Promise.reject(introuvable()) : Promise.resolve(billet);
  }

  private remplacer(billet: Billet): void {
    this.billets = this.billets.map((candidat) => (candidat.id === billet.id ? billet : candidat));
  }

  private async ajouter(id: string, message: Billet["messages"][number], statut: (actuel: Billet["statut"]) => Billet["statut"]): Promise<void> {
    const billet = await this.trouver(id);
    if (billet.statut === "FERME") throw new ErreurApi(409, "soutien.billet-ferme", []);
    this.remplacer({ ...billet, statut: statut(billet.statut), messages: [...billet.messages, message] });
  }
}

/** Capture factice : rend l'image donnée, ou rejette si `null` (navigateur incapable de la produire). */
export class CaptureEcranFactice implements CaptureEcran {
  captures = 0;

  constructor(private readonly image: Capture | null = { base64: "iVBORw0KGgo=", type: "image/png" }) {}

  capturer(): Promise<Capture> {
    this.captures += 1;
    return this.image === null ? Promise.reject(new Error("capture impossible")) : Promise.resolve(this.image);
  }
}
