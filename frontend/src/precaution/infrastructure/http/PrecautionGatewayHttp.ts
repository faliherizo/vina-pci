import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { PrecautionGateway } from "../../application/port/PrecautionGateway";
import type {
  DesignationPrecaution, InstallationGeree, LeveePrecaution, NouvellePrecaution, PagePrecautions, ParametresPrecaution,
} from "../../domaine/modele/Precaution";
import type { IdentifiantCreeDto, InstallationDto, PagePrecautionsDto, ParametresPrecautionDto } from "../dto/PrecautionDto";
import {
  versDemandeDeclaration, versDemandeDesignation, versDemandeLevee, versParametres, versPrecaution,
} from "../mappeur/mappeurPrecaution";
import { TAILLE_PAGE } from "../../../commun/domaine/regle/pagination";

const PARAMETRES = "/api/v1/precaution/parametres";

function precautions(patient: string): string {
  return `/api/v1/patients/${encodeURIComponent(patient)}/precautions`;
}

export class PrecautionGatewayHttp implements PrecautionGateway {
  constructor(private readonly http: ClientHttp) {}

  async lister(patient: string, page: number): Promise<PagePrecautions> {
    const dto = await this.http.lire<PagePrecautionsDto>(`${precautions(patient)}?page=${String(page)}&taille=${String(TAILLE_PAGE)}`);
    return { elements: dto.elements.map(versPrecaution), page: dto.page, totalPages: dto.totalPages };
  }

  async declarer(patient: string, nouvelle: NouvellePrecaution): Promise<string> {
    return (await this.http.envoyer<IdentifiantCreeDto>(precautions(patient), versDemandeDeclaration(nouvelle))).id;
  }

  async lever(patient: string, precaution: string, levee: LeveePrecaution): Promise<void> {
    await this.http.envoyer<unknown>(`${precautions(patient)}/${encodeURIComponent(precaution)}/levee`, versDemandeLevee(levee));
  }

  async lireParametres(): Promise<ParametresPrecaution> {
    return versParametres(await this.http.lire<ParametresPrecautionDto>(PARAMETRES));
  }

  async designer(designation: DesignationPrecaution): Promise<void> {
    await this.http.envoyer<unknown>(PARAMETRES, versDemandeDesignation(designation));
  }

  async listerInstallations(): Promise<readonly InstallationGeree[]> {
    const installations = await this.http.lire<readonly InstallationDto[]>("/api/v1/installations");
    return installations.filter((installation) => installation.estActive)
      .map((installation) => ({ id: installation.id, code: installation.code, nom: installation.nom }));
  }
}
