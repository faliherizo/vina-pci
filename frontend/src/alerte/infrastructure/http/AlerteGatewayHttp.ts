import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { AlerteGateway } from "../../application/port/AlerteGateway";
import type {
  Alerte, DesignationAlerte, InstallationAlerte, LeveePortage, NouveauPortage, Page, ParametresAlerte, Portage,
} from "../../domaine/modele/Alerte";
import type { AlerteDto, IdentifiantCreeDto, InstallationDto, PageDto, ParametresAlerteDto, PortageDto } from "../dto/AlerteDto";
import { sansVides, versAlerte, versParametres, versPortage } from "../mappeur/mappeurAlerte";
import { TAILLE_PAGE } from "../../../commun/domaine/regle/pagination";

const ALERTES = "/api/v1/alertes";

function portages(patient: string): string {
  return `/api/v1/patients/${encodeURIComponent(patient)}/portages`;
}

export class AlerteGatewayHttp implements AlerteGateway {
  constructor(private readonly http: ClientHttp) {}

  async listerAlertes(page: number, enAttente: boolean): Promise<Page<Alerte>> {
    const dto = await this.http.lire<PageDto<AlerteDto>>(
      `${ALERTES}?enAttente=${String(enAttente)}&page=${String(page)}&taille=${String(TAILLE_PAGE)}`);
    return { elements: dto.elements.map(versAlerte), page: dto.page, totalPages: dto.totalPages, total: dto.total };
  }

  async accuser(alerte: string): Promise<void> {
    await this.http.envoyer<unknown>(`${ALERTES}/${encodeURIComponent(alerte)}/accuse`, {});
  }

  async listerPortages(patient: string, page: number): Promise<Page<Portage>> {
    const dto = await this.http.lire<PageDto<PortageDto>>(`${portages(patient)}?page=${String(page)}&taille=${String(TAILLE_PAGE)}`);
    return { elements: dto.elements.map(versPortage), page: dto.page, totalPages: dto.totalPages, total: dto.total };
  }

  async declarerPortage(patient: string, nouveau: NouveauPortage): Promise<string> {
    return (await this.http.envoyer<IdentifiantCreeDto>(portages(patient), sansVides(nouveau))).id;
  }

  async leverPortage(patient: string, portage: string, levee: LeveePortage): Promise<void> {
    await this.http.envoyer<unknown>(`${portages(patient)}/${encodeURIComponent(portage)}/levee`, sansVides(levee));
  }

  async lireParametres(): Promise<ParametresAlerte> {
    return versParametres(await this.http.lire<ParametresAlerteDto>(`${ALERTES}/parametres`));
  }

  async designer(designation: DesignationAlerte): Promise<void> {
    await this.http.envoyer<unknown>(`${ALERTES}/parametres`, Object.fromEntries(Object.entries(designation)
      .filter(([, valeur]) => valeur !== null)));
  }

  async listerInstallations(): Promise<readonly InstallationAlerte[]> {
    const installations = await this.http.lire<readonly InstallationDto[]>("/api/v1/installations");
    return installations.filter((installation) => installation.estActive)
      .map((installation) => ({ id: installation.id, code: installation.code, nom: installation.nom }));
  }
}
