import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { EvenementGateway } from "../../application/port/EvenementGateway";
import type { Evenement, FormulaireSaisie, InstallationEvenement, NouvelEvenement, Page } from "../../domaine/modele/Evenement";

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
}
