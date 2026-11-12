import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { SurveillanceGateway } from "../../application/port/SurveillanceGateway";
import type { Critere, Definition, NouvelleDefinition, ParametresSurveillance, Simulation } from "../../domaine/modele/Surveillance";
import type {
  DefinitionDto, IdentifiantCreeDto, NumeroVersionDto, ParametresSurveillanceDto, SimulationDto,
} from "../dto/SurveillanceDto";
import { versDefinition, versDemandeCriteres, versDemandeDefinition, versParametres } from "../mappeur/mappeurSurveillance";

const SURVEILLANCE = "/api/v1/surveillance";

function definitionDe(id: string): string {
  return `${SURVEILLANCE}/definitions/${encodeURIComponent(id)}`;
}

export class SurveillanceGatewayHttp implements SurveillanceGateway {
  constructor(private readonly http: ClientHttp) {}

  async listerDefinitions(): Promise<readonly Definition[]> {
    return (await this.http.lire<readonly DefinitionDto[]>(`${SURVEILLANCE}/definitions`)).map(versDefinition);
  }

  async creerDefinition(nouvelle: NouvelleDefinition): Promise<string> {
    return (await this.http.envoyer<IdentifiantCreeDto>(`${SURVEILLANCE}/definitions`, versDemandeDefinition(nouvelle))).id;
  }

  async rediger(definition: string, criteres: readonly Critere[]): Promise<number> {
    return (await this.http.envoyer<NumeroVersionDto>(`${definitionDe(definition)}/versions`, versDemandeCriteres(criteres))).numero;
  }

  async publier(definition: string, effetDu: string): Promise<void> {
    await this.http.envoyer<unknown>(`${definitionDe(definition)}/publication`, effetDu === "" ? {} : { effetDu });
  }

  simuler(definition: string, numero: number, jours: number): Promise<Simulation> {
    return this.http.lire<SimulationDto>(`${definitionDe(definition)}/versions/${String(numero)}/simulation?jours=${String(jours)}`);
  }

  async lireParametres(): Promise<ParametresSurveillance> {
    return versParametres(await this.http.lire<ParametresSurveillanceDto>(`${SURVEILLANCE}/parametres`));
  }

  async designer(catalogueProgrammes: string | null): Promise<void> {
    await this.http.envoyer<unknown>(`${SURVEILLANCE}/parametres`,
      catalogueProgrammes === null ? {} : { catalogueProgrammesId: catalogueProgrammes });
  }
}
