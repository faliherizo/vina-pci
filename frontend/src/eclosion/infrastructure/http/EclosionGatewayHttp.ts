import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { EclosionGateway } from "../../application/port/EclosionGateway";
import type {
  CasCandidat, DesignationEclosion, DetailEclosion, Eclosion, InstallationEclosion, NouvelleEclosion, Page, ParametresEclosion,
  Perimetre, Rattachement, RegleSignal, Signal,
} from "../../domaine/modele/Eclosion";
import type {
  CasDto, DetailEclosionDto, EclosionDto, IdentifiantCreeDto, InstallationDto, PageDto, ParametresEclosionDto, SignalDto,
} from "../dto/EclosionDto";
import { sansVides, versCandidat, versDetail, versEclosion, versParametres } from "../mappeur/mappeurEclosion";
import { TAILLE_PAGE } from "../../../commun/domaine/regle/pagination";

const ECLOSIONS = "/api/v1/eclosions";

function eclosion(id: string): string {
  return `${ECLOSIONS}/${encodeURIComponent(id)}`;
}

export class EclosionGatewayHttp implements EclosionGateway {
  constructor(private readonly http: ClientHttp) {}

  async listerEclosions(page: number, ouvertes: boolean): Promise<Page<Eclosion>> {
    const dto = await this.http.lire<PageDto<EclosionDto>>(
      `${ECLOSIONS}?ouvertes=${String(ouvertes)}&page=${String(page)}&taille=${String(TAILLE_PAGE)}`);
    return { elements: dto.elements.map(versEclosion), page: dto.page, totalPages: dto.totalPages, total: dto.total };
  }

  async lireEclosion(id: string): Promise<DetailEclosion> {
    return versDetail(await this.http.lire<DetailEclosionDto>(eclosion(id)));
  }

  async ouvrir(nouvelle: NouvelleEclosion): Promise<string> {
    return (await this.http.envoyer<IdentifiantCreeDto>(ECLOSIONS, sansVides(nouvelle))).id;
  }

  async ajuster(id: string, perimetre: Perimetre): Promise<void> {
    await this.http.envoyer<unknown>(`${eclosion(id)}/perimetre`, perimetre);
  }

  async rattacher(id: string, rattachement: Rattachement): Promise<void> {
    await this.http.envoyer<unknown>(`${eclosion(id)}/cas`, rattachement);
  }

  async cloturer(id: string, fin: string): Promise<void> {
    await this.http.envoyer<unknown>(`${eclosion(id)}/cloture`, fin === "" ? {} : { fin });
  }

  async listerSignaux(): Promise<readonly Signal[]> {
    return this.http.lire<readonly SignalDto[]>(`${ECLOSIONS}/signaux`);
  }

  async lireParametres(): Promise<ParametresEclosion> {
    return versParametres(await this.http.lire<ParametresEclosionDto>(`${ECLOSIONS}/parametres`));
  }

  async designer(designation: DesignationEclosion): Promise<void> {
    await this.http.envoyer<unknown>(`${ECLOSIONS}/parametres/catalogues`, Object.fromEntries(Object.entries(designation)
      .filter(([, valeur]) => valeur !== null)));
  }

  async definirRegles(regles: readonly RegleSignal[]): Promise<void> {
    await this.http.envoyer<unknown>(`${ECLOSIONS}/parametres/signaux`, { regles });
  }

  async listerInstallations(): Promise<readonly InstallationEclosion[]> {
    const installations = await this.http.lire<readonly InstallationDto[]>("/api/v1/installations");
    return installations.filter((installation) => installation.estActive)
      .map((installation) => ({ id: installation.id, code: installation.code, nom: installation.nom }));
  }

  async listerCas(page: number): Promise<Page<CasCandidat>> {
    const dto = await this.http.lire<PageDto<CasDto>>(`/api/v1/surveillance/cas?page=${String(page)}&taille=${String(TAILLE_PAGE)}`);
    return { elements: dto.elements.map(versCandidat), page: dto.page, totalPages: dto.totalPages, total: dto.total };
  }
}
