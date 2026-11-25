import type { EvenementGateway } from "../evenement/application/port/EvenementGateway";
import type { CriteresRapport, Evenement, FormulaireAlerte, FormulaireSaisie, InstallationEvenement, NouvelEvenement, Page, RapportEvenements } from "../evenement/domaine/modele/Evenement";
import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";

/** Doublure des événements : formulaires et installations fixés par le test, mêmes refus par champ que l'API. */
export class EvenementMemoire implements EvenementGateway {
  formulaires: FormulaireSaisie[] = [];
  installations: InstallationEvenement[] = [];
  evenements: Evenement[] = [];
  private compteur = 0;

  /** ST-19 : rapport fixé par le test ; même refus que l'API pour une période inversée. */
  rapport: RapportEvenements = { total: 0, repartition: [], elements: [], page: 1, totalPages: 0 };
  readonly demandesRapport: CriteresRapport[] = [];

  rapporter(criteres: CriteresRapport): Promise<RapportEvenements> {
    this.demandesRapport.push(criteres);
    if (criteres.debut !== "" && criteres.fin !== "" && criteres.fin < criteres.debut) {
      return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ: "periode", code: "evenement.rapport.periode-invalide" }]));
    }
    return Promise.resolve(this.rapport);
  }

  /** ST-23 : formulaires d'alerte ; `alertesRefusees` simule un utilisateur sans evenement.administrer. */
  formulairesAlerte: FormulaireAlerte[] = [];
  alertesRefusees = false;

  lireAlertes(): Promise<readonly FormulaireAlerte[]> {
    if (this.alertesRefusees) return Promise.reject(new ErreurApi(403, "commun.securite.acces-refuse", []));
    return Promise.resolve([...this.formulairesAlerte]);
  }

  designerAlertes(formulaires: readonly string[]): Promise<void> {
    if (formulaires.some((id) => !this.formulairesAlerte.some((formulaire) => formulaire.id === id))) {
      return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ: "formulaires", code: "evenement.alertes.formulaire-inconnu" }]));
    }
    this.formulairesAlerte = this.formulairesAlerte.map((formulaire) => ({ ...formulaire, designe: formulaires.includes(formulaire.id) }));
    return Promise.resolve();
  }

  listerFormulaires(): Promise<readonly FormulaireSaisie[]> {
    return Promise.resolve([...this.formulaires]);
  }

  listerEvenements(_patient: string, page: number): Promise<Page<Evenement>> {
    return Promise.resolve({ elements: [...this.evenements], page, totalPages: 1 });
  }

  saisir(_patient: string, nouvel: NouvelEvenement): Promise<string> {
    const formulaire = this.formulaires.find((candidat) => candidat.id === nouvel.formulaireId);
    const manquant = formulaire?.champs.find((champ) => champ.estObligatoire && (nouvel.valeurs[champ.code] ?? "").trim() === "");
    if (manquant !== undefined) {
      return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ: `valeurs.${manquant.code}`, code: "evenement.valeur.requise" }]));
    }
    this.compteur += 1;
    const id = `ev-${String(this.compteur)}`;
    this.evenements = [{ id, formulaire: formulaire ?? null, version: formulaire?.version ?? 1, installationId: nouvel.installationId,
      moment: nouvel.moment, valeurs: Object.fromEntries(Object.entries(nouvel.valeurs).filter(([, valeur]) => valeur !== "")),
      valeursDeListe: {}, declarePar: "moi" }, ...this.evenements];
    return Promise.resolve(id);
  }

  listerInstallations(): Promise<readonly InstallationEvenement[]> {
    return Promise.resolve([...this.installations]);
  }
}
