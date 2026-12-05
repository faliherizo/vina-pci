import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import type { ExtractionGateway } from "../extraction/application/port/ExtractionGateway";
import type { CleEmise, CleExtraction, NouvelleCle, PageClesExtraction } from "../extraction/domaine/modele/CleExtraction";

/** Doublure des clés d'extraction (ST-45) : mêmes refus que l'API pour un libellé vide ou une durée hors bornes. */
export class ExtractionMemoire implements ExtractionGateway {
  public emises: NouvelleCle[] = [];

  constructor(public cles: CleExtraction[] = []) {}

  lister(page: number): Promise<PageClesExtraction> {
    return Promise.resolve({ elements: this.cles.slice((page - 1) * 20, page * 20), page, totalPages: Math.ceil(this.cles.length / 20),
      total: this.cles.length });
  }

  emettre(nouvelle: NouvelleCle): Promise<CleEmise> {
    if (nouvelle.libelle === "") {
      return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ: "libelle", code: "extraction.libelle-invalide" }]));
    }
    this.emises.push(nouvelle);
    const id = `c-${String(this.cles.length + 1)}`;
    this.cles = [{ id, libelle: nouvelle.libelle, etat: "ACTIVE", emiseLe: "2026-12-05T14:00:00Z", expireLe: "2027-01-04T14:00:00Z",
      revoqueeLe: null, derniereUtilisation: null }, ...this.cles];
    return Promise.resolve({ id, cle: `pci_ext_tenant_${id}.secret-fictif`, expireLe: "2027-01-04T14:00:00Z" });
  }

  revoquer(id: string): Promise<void> {
    if (!this.cles.some((cle) => cle.id === id)) {
      return Promise.reject(new ErreurApi(404, "extraction.cle-introuvable", []));
    }
    this.cles = this.cles.map((cle) => (cle.id === id ? { ...cle, etat: "REVOQUEE", revoqueeLe: "2026-12-05T15:00:00Z" } : cle));
    return Promise.resolve();
  }
}
