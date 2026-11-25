import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { EvenementGateway } from "../../application/port/EvenementGateway";
import type { CriteresRapport, Evenement, FormulaireAlerte, FormulaireSaisie, InstallationEvenement, NouvelEvenement, Page, RapportEvenements } from "../../domaine/modele/Evenement";
import { TAILLE_PAGE } from "../../../commun/domaine/regle/pagination";

function chemin(patient: string): string {
  return `/api/v1/patients/${encodeURIComponent(patient)}/evenements`;
}

/** Valeurs envoyées : un champ laissé vide n'est pas transmis. */
function sansVides(valeurs: Readonly<Record<string, string>>): Record<string, string> {
  return Object.fromEntries(Object.entries(valeurs).filter(([, valeur]) => valeur.trim() !== ""));
}

export class EvenementGatewayHttp implements EvenementGateway {
  constructor(private readonly http: ClientHttp) {}

  listerFormulaires(): Promise<readonly FormulaireSaisie[]> {
    return this.http.lire<readonly FormulaireSaisie[]>("/api/v1/evenements/formulaires");
  }

  listerEvenements(patient: string, page: number): Promise<Page<Evenement>> {
    return this.http.lire<Page<Evenement>>(`${chemin(patient)}?page=${String(page)}&taille=10`);
  }

  async saisir(patient: string, nouvel: NouvelEvenement): Promise<string> {
    const corps = { ...(nouvel.formulaireId === "" ? {} : { formulaireId: nouvel.formulaireId }),
      ...(nouvel.installationId === "" ? {} : { installationId: nouvel.installationId }), ...(nouvel.moment === "" ? {} : { moment: nouvel.moment }),
      valeurs: sansVides(nouvel.valeurs) };
    return (await this.http.envoyer<{ readonly id: string }>(chemin(patient), corps)).id;
  }

  async listerInstallations(): Promise<readonly InstallationEvenement[]> {
    const installations = await this.http.lire<readonly (InstallationEvenement & { readonly estActive: boolean })[]>("/api/v1/installations");
    return installations.filter((installation) => installation.estActive)
      .map((installation) => ({ id: installation.id, code: installation.code, nom: installation.nom }));
  }

  async lireAlertes(): Promise<readonly FormulaireAlerte[]> {
    return (await this.http.lire<{ readonly formulaires: readonly FormulaireAlerte[] }>("/api/v1/evenements/alertes")).formulaires;
  }

  designerAlertes(formulaires: readonly string[]): Promise<void> {
    return this.http.envoyer<undefined>("/api/v1/evenements/alertes", { formulaires });
  }

  async rapporter(criteres: CriteresRapport): Promise<RapportEvenements> {
    const { page, ...filtres } = criteres;
    const parametres = new URLSearchParams(Object.entries(filtres).filter(([, valeur]) => valeur !== ""));
    parametres.set("page", String(page));
    parametres.set("taille", String(TAILLE_PAGE));
    const dto = await this.http.lire<RapportEvenements>(`/api/v1/evenements/rapport?${parametres.toString()}`);
    return { total: dto.total, page: dto.page, totalPages: dto.totalPages,
      repartition: dto.repartition.map((compte) => ({ valeur: compte.valeur ?? null, nombre: compte.nombre })),
      elements: dto.elements.map((ligne) => ({ evenement: ligne.evenement, patientId: ligne.patientId, installationId: ligne.installationId,
        moment: ligne.moment, valeur: ligne.valeur ?? null })) };
  }
}
