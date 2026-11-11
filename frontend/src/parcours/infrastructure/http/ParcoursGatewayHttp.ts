import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { ParcoursGateway } from "../../application/port/ParcoursGateway";
import type { Sejour } from "../../domaine/modele/Parcours";
import type { InstallationDto, SejourDto, UniteDto } from "../dto/ParcoursDto";
import { versSejour } from "../mappeur/mappeurParcours";

/** Séjours du patient, puis libellés des installations et des unités qu'ils mentionnent (référentiels bornés de MT-03). */
export class ParcoursGatewayHttp implements ParcoursGateway {
  constructor(private readonly http: ClientHttp) {}

  async listerSejours(patient: string): Promise<readonly Sejour[]> {
    const sejours = await this.http.lire<readonly SejourDto[]>(`/api/v1/patients/${encodeURIComponent(patient)}/sejours`);
    if (sejours.length === 0) return [];
    const installations = await this.http.lire<readonly InstallationDto[]>("/api/v1/installations");
    const concernees = [...new Set(sejours.map((sejour) => sejour.installationId))];
    const unites = (await Promise.all(concernees.map((installation) => this.http.lire<readonly UniteDto[]>(
      `/api/v1/installations/${encodeURIComponent(installation)}/unites`)))).flat();
    const libelles = {
      installations: new Map(installations.map((installation) => [installation.id, `${installation.code} — ${installation.nom}`])),
      unites: new Map(unites.map((unite) => [unite.id, `${unite.code} — ${unite.nom}`])),
    };
    return sejours.map((sejour) => versSejour(sejour, libelles));
  }
}
