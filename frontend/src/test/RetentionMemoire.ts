import type { RetentionGateway } from "../retention/application/port/RetentionGateway";
import type { DureesRetention, PagePurges, PurgeConsignee } from "../retention/domaine/modele/Retention";
import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";

const CATEGORIES = [{ nom: "TRACES_MESSAGES", minimum: 30, maximum: 3650 }, { nom: "NOTIFICATIONS", minimum: 30, maximum: 3650 },
  { nom: "CONSULTATIONS_SENSIBLES", minimum: 365, maximum: 3650 }];
const REFUS = new ErreurApi(403, "commun.securite.acces-refuse", []);

/** Doublure de la rétention : durées et registre fixés par le test, mêmes refus par champ que l'API. */
export class RetentionMemoire implements RetentionGateway {
  durees: Record<string, number> = {};
  purges: PurgeConsignee[] = [];
  /** Simule un utilisateur sans la permission retention.administrer. */
  estRefuse = false;

  lireDurees(): Promise<DureesRetention> {
    if (this.estRefuse) return Promise.reject(REFUS);
    return Promise.resolve({ durees: { ...this.durees }, categories: CATEGORIES });
  }

  definirDurees(durees: Readonly<Record<string, number>>): Promise<void> {
    // Une durée hors bornes (ou NaN) diffère de sa valeur ramenée dans les bornes.
    const horsBornes = CATEGORIES.filter((categorie) => categorie.nom in durees).find((categorie) => {
      const jours = Number(durees[categorie.nom]);
      return Math.min(Math.max(jours, categorie.minimum), categorie.maximum) !== jours;
    });
    if (horsBornes !== undefined) {
      return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ: `durees.${horsBornes.nom}`,
        code: "retention.duree-hors-bornes" }]));
    }
    this.durees = { ...durees };
    return Promise.resolve();
  }

  listerPurges(page: number): Promise<PagePurges> {
    if (this.estRefuse) return Promise.reject(REFUS);
    return Promise.resolve({ elements: this.purges.slice((page - 1) * 20, page * 20), page, totalPages: Math.ceil(this.purges.length / 20),
      total: this.purges.length });
  }
}
