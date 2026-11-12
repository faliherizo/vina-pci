import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { ConfigurationGateway } from "../../application/port/ConfigurationGateway";
import type { CatalogueTenant, ChampSaisi, Formulaire, NouveauFormulaire } from "../../domaine/modele/Formulaire";
import type { Session, TableauDeBord } from "../../domaine/modele/Session";

const RACINE = "/api/v1/configuration";
const FORMULAIRES = `${RACINE}/formulaires`;

/** Nombre saisi, ou absent si vide (le serveur refuse un texte non numérique par champ). */
function nombre(texte: string): number | string | undefined {
  if (texte.trim() === "") return undefined;
  const valeur = Number(texte);
  return Number.isNaN(valeur) ? texte : valeur;
}

/** Champ envoyé : les contraintes laissées vides ne sont pas transmises. */
function champ(saisi: ChampSaisi): Record<string, unknown> {
  return Object.fromEntries(Object.entries({ code: saisi.code, libelles: { "fr-CA": saisi.libelle }, type: saisi.type,
    estObligatoire: saisi.estObligatoire, longueurMaximale: nombre(saisi.longueurMaximale), minimum: nombre(saisi.minimum),
    maximum: nombre(saisi.maximum), catalogueId: saisi.catalogueId === "" ? undefined : saisi.catalogueId })
    .filter(([, valeur]) => valeur !== undefined && valeur !== ""));
}

export class ConfigurationGatewayHttp implements ConfigurationGateway {
  constructor(private readonly http: ClientHttp) {}

  lireSession(): Promise<Session> {
    return this.http.lire<Session>(`${RACINE}/session`);
  }

  lireTableauDeBord(): Promise<TableauDeBord> {
    return this.http.lire<TableauDeBord>(`${RACINE}/tableau-de-bord`);
  }

  async definirTableauDeBord(indicateurs: readonly string[]): Promise<void> {
    await this.http.envoyer<unknown>(`${RACINE}/tableau-de-bord`, { indicateurs });
  }

  listerFormulaires(): Promise<readonly Formulaire[]> {
    return this.http.lire<readonly Formulaire[]>(FORMULAIRES);
  }

  async creerFormulaire(nouveau: NouveauFormulaire): Promise<string> {
    return (await this.http.envoyer<{ readonly id: string }>(FORMULAIRES, { ...(nouveau.code === "" ? {} : { code: nouveau.code }),
      libelles: nouveau.libelleFr === "" ? {} : { "fr-CA": nouveau.libelleFr }, champs: nouveau.champs.map(champ) })).id;
  }

  async redigerFormulaire(formulaire: string, champs: readonly ChampSaisi[]): Promise<void> {
    await this.http.envoyer<unknown>(`${FORMULAIRES}/${encodeURIComponent(formulaire)}/brouillon`, { champs: champs.map(champ) });
  }

  async publierFormulaire(formulaire: string): Promise<void> {
    await this.http.envoyer<unknown>(`${FORMULAIRES}/${encodeURIComponent(formulaire)}/publication`, {});
  }

  async listerCatalogues(): Promise<readonly CatalogueTenant[]> {
    return (await this.http.lire<readonly CatalogueTenant[]>("/api/v1/referentiels/catalogues")).map((catalogue) => ({ id: catalogue.id,
      code: catalogue.code }));
  }
}
