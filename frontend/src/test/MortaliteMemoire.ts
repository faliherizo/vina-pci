import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import type { MortaliteGateway } from "../mortalite/application/port/MortaliteGateway";
import {
  IMPUTABILITES, type ComplementDeces, type CriteresRapportMortalite, type Deces, type InstallationMortalite, type NouveauDeces, type RapportMortalite,
  type ValeurLibellee,
} from "../mortalite/domaine/modele/Mortalite";

export const RAPPORT_MORTALITE_VIDE: RapportMortalite = { totaux: { deces: 0, associes: 0, attribuables: 0 }, elements: [], page: 1, totalPages: 0 };

/** Erreurs de champ de la déclaration, toutes ensemble comme l'API (règle 1). */
function erreursDeclaration(nouveau: NouveauDeces): readonly { champ: string; code: string }[] {
  return [
    nouveau.installationId === "" ? { champ: "installationId", code: "mortalite.installation-requise" } : null,
    nouveau.date === "" ? { champ: "date", code: "mortalite.date-requise" } : null,
    nouveau.cause === "" ? { champ: "cause", code: "mortalite.cause-requise" } : null,
    (IMPUTABILITES as readonly string[]).includes(nouveau.imputabilite) ? null : { champ: "imputabilite", code: "mortalite.imputabilite-inconnue" },
  ].filter((erreur) => erreur !== null);
}

/** Provenance d'un décès saisi sans modification (ST-34). */
export const ORIGINE_SAISIE = { date: "SAISIE", cause: "SAISIE", dateSaisieRemplacee: null, modifiePar: null, modifieLe: null } as const;

/** Erreurs de champ du complément (ST-34, R-8), toutes ensemble comme l'API. */
function erreursComplement(complement: ComplementDeces): readonly { champ: string; code: string }[] {
  return [
    complement.cause === "" ? { champ: "cause", code: "mortalite.cause-requise" } : null,
    (IMPUTABILITES as readonly string[]).includes(complement.imputabilite) ? null : { champ: "imputabilite", code: "mortalite.imputabilite-inconnue" },
  ].filter((erreur) => erreur !== null);
}

/** Doublure en mémoire : mêmes refus que l'API (400 par champ, 409 décès déjà déclaré, 404 introuvable, 422 déjà retiré, période inversée). */
export class MortaliteMemoire implements MortaliteGateway {
  /** Décès par patient ; `retire` : déclaration retirée, conservée pour la traçabilité. */
  readonly deces = new Map<string, Deces & { retire: boolean }>();
  installations: InstallationMortalite[] = [];
  agents: ValeurLibellee[] = [];
  programmes: ValeurLibellee[] = [];
  rapport: RapportMortalite = RAPPORT_MORTALITE_VIDE;
  readonly demandesRapport: CriteresRapportMortalite[] = [];
  private compteur = 0;

  lireDeces(patient: string): Promise<Deces | null> {
    const deces = this.deces.get(patient);
    return Promise.resolve(deces === undefined || deces.retire ? null : deces);
  }

  declarer(patient: string, nouveau: NouveauDeces): Promise<string> {
    const erreurs = erreursDeclaration(nouveau);
    if (erreurs.length > 0) return Promise.reject(new ErreurApi(400, "commun.validation.invalide", erreurs));
    if (this.deces.get(patient)?.retire === false) return Promise.reject(new ErreurApi(409, "mortalite.deces-deja-declare"));
    this.compteur += 1;
    const id = `d-${String(this.compteur)}`;
    this.deces.set(patient, { ...nouveau, id, patientId: patient, declarePar: "moi", declareLe: "2026-11-24T10:00:00Z", origine: ORIGINE_SAISIE,
      retire: false });
    return Promise.resolve(id);
  }

  retirer(patient: string, deces: string): Promise<void> {
    const courant = this.deces.get(patient);
    if (courant?.id !== deces) return Promise.reject(new ErreurApi(404, "mortalite.deces-introuvable"));
    if (courant.retire) return Promise.reject(new ErreurApi(422, "mortalite.deces-deja-retire"));
    this.deces.set(patient, { ...courant, retire: true });
    return Promise.resolve();
  }

  completer(patient: string, deces: string, complement: ComplementDeces): Promise<void> {
    const courant = this.deces.get(patient);
    if (courant?.id !== deces) return Promise.reject(new ErreurApi(404, "mortalite.deces-introuvable"));
    const erreurs = erreursComplement(complement);
    if (erreurs.length > 0) return Promise.reject(new ErreurApi(400, "commun.validation.invalide", erreurs));
    this.deces.set(patient, { ...courant, ...complement, origine: { ...courant.origine, cause: "SAISIE", modifiePar: "moi",
      modifieLe: "2026-11-24T11:00:00Z" } });
    return Promise.resolve();
  }

  rapporter(criteres: CriteresRapportMortalite): Promise<RapportMortalite> {
    this.demandesRapport.push(criteres);
    if (criteres.debut !== "" && criteres.fin !== "" && criteres.fin < criteres.debut) {
      return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ: "fin", code: "mortalite.rapport.periode-invalide" }]));
    }
    return Promise.resolve(this.rapport);
  }

  listerInstallations(): Promise<readonly InstallationMortalite[]> {
    return Promise.resolve([...this.installations]);
  }

  listerAgents(): Promise<readonly ValeurLibellee[]> {
    return Promise.resolve([...this.agents]);
  }

  listerProgrammes(): Promise<readonly ValeurLibellee[]> {
    return Promise.resolve([...this.programmes]);
  }
}
