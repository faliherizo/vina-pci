import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { IntegrationGateway } from "../../application/port/IntegrationGateway";
import type { FichierTelecharge } from "../../../commun/domaine/modele/FichierTelecharge";
import type {
  Connecteur, DemandeReprise, DescriptionCsv, Ecouteur, InstallationEmettrice, LotMigration, NouveauConnecteur, PageExceptions, PageLots,
  NatureReprise, PageRejets, PageReprises, Reprise,
} from "../../domaine/modele/Integration";
import type { ConnecteurDto, EcouteurDto, IdentifiantCreeDto, PageMessagesDto, TypeIdentifiantDto } from "../dto/IntegrationDto";
import { versConnecteur, versDemandeConnecteur, versEcouteur, versMessage } from "../mappeur/mappeurIntegration";
import { TAILLE_PAGE } from "../../../commun/domaine/regle/pagination";

const INTEGRATION = "/api/v1/integration";
const REPRISES = `${INTEGRATION}/reprises`;
/** Ressource de chaque nature : gabarit et reprise (ST-47 à ST-50). */
const RESSOURCES_REPRISE: Readonly<Record<NatureReprise, { readonly gabarit: string; readonly reprise: string }>> = {
  PORTAGE: { gabarit: `${REPRISES}/gabarit`, reprise: `${REPRISES}/portages` },
  PRECAUTION: { gabarit: `${REPRISES}/precautions/gabarit`, reprise: `${REPRISES}/precautions` },
  CAS: { gabarit: `${REPRISES}/cas/gabarit`, reprise: `${REPRISES}/cas` },
  ECLOSION: { gabarit: `${REPRISES}/eclosions/gabarit`, reprise: `${REPRISES}/eclosions` },
};

export class IntegrationGatewayHttp implements IntegrationGateway {
  constructor(private readonly http: ClientHttp) {}

  async listerConnecteurs(): Promise<readonly Connecteur[]> {
    return (await this.http.lire<readonly ConnecteurDto[]>(`${INTEGRATION}/connecteurs`)).map(versConnecteur);
  }

  async creerConnecteur(nouveau: NouveauConnecteur): Promise<string> {
    return (await this.http.envoyer<IdentifiantCreeDto>(`${INTEGRATION}/connecteurs`, versDemandeConnecteur(nouveau))).id;
  }

  async changerEtat(connecteur: string, actif: boolean): Promise<void> {
    await this.http.envoyer<unknown>(`${INTEGRATION}/connecteurs/${encodeURIComponent(connecteur)}/${actif ? "reactivation" : "desactivation"}`, {});
  }

  async listerExceptions(page: number): Promise<PageExceptions> {
    const dto = await this.http.lire<PageMessagesDto>(`${INTEGRATION}/exceptions?page=${String(page)}&taille=${String(TAILLE_PAGE)}`);
    return { elements: dto.elements.map(versMessage), page: dto.page, totalPages: dto.totalPages, total: dto.total };
  }

  listerInstallations(): Promise<readonly InstallationEmettrice[]> {
    return this.http.lire<readonly InstallationEmettrice[]>("/api/v1/installations");
  }

  async listerTypesIdentifiant(): Promise<readonly string[]> {
    const types = await this.http.lire<readonly TypeIdentifiantDto[]>("/api/v1/referentiels/types-identifiant");
    return types.filter((type) => type.estActif).map((type) => type.code);
  }

  chargerLot(connecteur: string, contenu: string, csv: DescriptionCsv | null): Promise<LotMigration> {
    return this.http.envoyer<LotMigration>(`${INTEGRATION}/connecteurs/${encodeURIComponent(connecteur)}/lots`,
      csv === null ? { contenu } : { contenu, format: "CSV", description: csv });
  }

  listerLots(page: number): Promise<PageLots> {
    return this.http.lire<PageLots>(`${INTEGRATION}/lots?page=${String(page)}&taille=${String(TAILLE_PAGE)}`);
  }

  async listerEcouteurs(): Promise<readonly Ecouteur[]> {
    return (await this.http.lire<readonly EcouteurDto[]>(`${INTEGRATION}/ecouteurs`)).map(versEcouteur);
  }

  telechargerGabaritReprise(nature: NatureReprise): Promise<FichierTelecharge> {
    return this.http.telecharger(RESSOURCES_REPRISE[nature].gabarit);
  }

  reprendre(nature: NatureReprise, demande: DemandeReprise): Promise<Reprise> {
    const { description, ...autres } = demande;
    return this.http.envoyer<Reprise>(RESSOURCES_REPRISE[nature].reprise, description === null ? autres : demande);
  }

  listerReprises(page: number): Promise<PageReprises> {
    return this.http.lire<PageReprises>(`${REPRISES}?page=${String(page)}&taille=${String(TAILLE_PAGE)}`);
  }

  listerRejetsReprise(reprise: string, page: number): Promise<PageRejets> {
    return this.http.lire<PageRejets>(`${REPRISES}/${encodeURIComponent(reprise)}/rejets?page=${String(page)}&taille=${String(TAILLE_PAGE)}`);
  }
}
