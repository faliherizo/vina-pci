import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { AlerteGateway } from "../../application/port/AlerteGateway";
import type {
  Alerte, Contact, DesignationAlerte, InstallationAlerte, LeveePortage, NouveauPortage, Page, ParametresAlerte, Portage,
  RechercheContacts, SuiviContacts,
} from "../../domaine/modele/Alerte";
import type {
  AlerteDto, ContactDto, IdentifiantCreeDto, InstallationDto, PageDto, ParametresAlerteDto, PortageDto, SuiviContactsDto, UniteDto,
} from "../dto/AlerteDto";
import { sansVides, versAlerte, versContact, versParametres, versPortage, versSuivi } from "../mappeur/mappeurAlerte";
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

  async rechercherContacts(patient: string, recherche: RechercheContacts): Promise<readonly Contact[]> {
    const criteres = new URLSearchParams({ patient, debut: `${recherche.debut}T00:00:00`, fin: `${recherche.fin}T23:59:59` });
    if (recherche.minutesMinimales !== "") criteres.set("minutesMinimales", recherche.minutesMinimales);
    const contacts = await this.http.lire<readonly ContactDto[]>(`${ALERTES}/contacts?${criteres.toString()}`);
    const installations = new Set(contacts.flatMap((contact) => contact.expositions.map((exposition) => exposition.installationId)));
    const unites = await this.libellesUnites([...installations]);
    return contacts.map((contact) => versContact(contact, unites));
  }

  async mettreSousSuivi(suivi: SuiviContacts): Promise<number> {
    return (await this.http.envoyer<SuiviContactsDto>(`${ALERTES}/contacts/suivis`, versSuivi(suivi))).crees;
  }

  /** Unités des seules installations des expositions (une ou deux en pratique), et non de tout le tenant. */
  private async libellesUnites(installations: readonly string[]): Promise<ReadonlyMap<string, string>> {
    const unites = await Promise.all(installations.map((installation) =>
      this.http.lire<readonly UniteDto[]>(`/api/v1/installations/${encodeURIComponent(installation)}/unites`)));
    return new Map(unites.flat().map((unite) => [unite.id, `${unite.code} — ${unite.nom}`]));
  }
}
