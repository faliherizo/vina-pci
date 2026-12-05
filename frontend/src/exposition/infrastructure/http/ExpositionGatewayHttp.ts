import { TAILLE_PAGE } from "../../../commun/domaine/regle/pagination";
import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { ExpositionGateway } from "../../application/port/ExpositionGateway";
import type {
  DemandeDenominateurs, Denombrement, Denominateurs, Exposition, InstallationExposition, NouvelleExposition, Page, ParametresExposition,
} from "../../domaine/modele/Exposition";
import type { DenominateursDto, ExpositionDto, IdentifiantCreeDto, InstallationDto, PageDto, ParametresExpositionDto } from "../dto/ExpositionDto";
import { sansVides, versExposition, versParametres } from "../mappeur/mappeurExposition";

const PARAMETRES = "/api/v1/expositions/parametres";
/** Rôle du catalogue des chirurgiens, désigné dans le référentiel du tenant (ST-37, ADR 0046). */
const ROLE_CHIRURGIENS = "exposition.chirurgien";

function expositions(patient: string): string {
  return `/api/v1/patients/${encodeURIComponent(patient)}/expositions`;
}

export class ExpositionGatewayHttp implements ExpositionGateway {
  constructor(private readonly http: ClientHttp) {}

  async listerExpositions(patient: string, page: number): Promise<Page<Exposition>> {
    const dto = await this.http.lire<PageDto<ExpositionDto>>(`${expositions(patient)}?page=${String(page)}&taille=${String(TAILLE_PAGE)}`);
    return { elements: dto.elements.map(versExposition), page: dto.page, totalPages: dto.totalPages };
  }

  async declarer(patient: string, nouvelle: NouvelleExposition): Promise<string> {
    return (await this.http.envoyer<IdentifiantCreeDto>(expositions(patient), sansVides(nouvelle))).id;
  }

  async retirer(patient: string, exposition: string, fin: string): Promise<void> {
    await this.http.envoyer<unknown>(`${expositions(patient)}/${encodeURIComponent(exposition)}/retrait`, fin === "" ? {} : { fin });
  }

  async calculerDenominateurs(demande: DemandeDenominateurs): Promise<Denominateurs> {
    const parametres = new URLSearchParams({ installationId: demande.installationId });
    if (demande.debut !== "") parametres.set("debut", demande.debut);
    if (demande.fin !== "") parametres.set("fin", demande.fin);
    return this.http.lire<DenominateursDto>(`/api/v1/expositions/denominateurs?${parametres.toString()}`);
  }

  async lireParametres(): Promise<ParametresExposition> {
    return versParametres(await this.http.lire<ParametresExpositionDto>(PARAMETRES));
  }

  async designer(catalogueTypesId: string | null): Promise<void> {
    await this.http.envoyer<unknown>(`${PARAMETRES}/catalogue`, catalogueTypesId === null ? {} : { catalogueTypesId });
  }

  async designerChirurgiens(catalogueChirurgiensId: string | null): Promise<void> {
    await this.http.envoyer<unknown>("/api/v1/referentiels/designations",
      { role: ROLE_CHIRURGIENS, ...(catalogueChirurgiensId === null ? {} : { catalogueId: catalogueChirurgiensId }) });
  }

  async definirDenombrements(denombrements: readonly Denombrement[]): Promise<void> {
    await this.http.envoyer<unknown>(`${PARAMETRES}/denombrements`, { denombrements });
  }

  async listerInstallations(): Promise<readonly InstallationExposition[]> {
    const installations = await this.http.lire<readonly InstallationDto[]>("/api/v1/installations");
    return installations.filter((installation) => installation.estActive)
      .map((installation) => ({ id: installation.id, code: installation.code, nom: installation.nom }));
  }
}
