import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { MortaliteGateway } from "../../application/port/MortaliteGateway";
import type {
  ComplementDeces, CriteresRapportMortalite, Deces, InstallationMortalite, NouveauDeces, RapportMortalite, ValeurLibellee,
} from "../../domaine/modele/Mortalite";
import type {
  DecesPatientDto, IdentifiantCreeDto, InstallationDto, ParametresAlerteDto, ParametresSurveillanceDto, RapportMortaliteDto,
} from "../dto/MortaliteDto";
import { parametresRapport, versDeces, versRapport, versValeur } from "../mappeur/mappeurMortalite";

function deces(patient: string): string {
  return `/api/v1/patients/${encodeURIComponent(patient)}/deces`;
}

export class MortaliteGatewayHttp implements MortaliteGateway {
  constructor(private readonly http: ClientHttp) {}

  async lireDeces(patient: string): Promise<Deces | null> {
    const dto = (await this.http.lire<DecesPatientDto>(deces(patient))).deces;
    return dto == null ? null : versDeces(dto);
  }

  async declarer(patient: string, nouveau: NouveauDeces): Promise<string> {
    const corps = Object.fromEntries(Object.entries(nouveau).filter(([, valeur]) => valeur !== ""));
    return (await this.http.envoyer<IdentifiantCreeDto>(deces(patient), corps)).id;
  }

  async retirer(patient: string, decesId: string): Promise<void> {
    await this.http.envoyer<unknown>(`${deces(patient)}/${encodeURIComponent(decesId)}/retrait`, {});
  }

  async completer(patient: string, decesId: string, complement: ComplementDeces): Promise<void> {
    const corps = Object.fromEntries(Object.entries(complement).filter(([, valeur]) => valeur !== ""));
    await this.http.envoyer<unknown>(`${deces(patient)}/${encodeURIComponent(decesId)}/complement`, corps);
  }

  async rapporter(criteres: CriteresRapportMortalite): Promise<RapportMortalite> {
    return versRapport(await this.http.lire<RapportMortaliteDto>(`/api/v1/mortalite/rapport?${parametresRapport(criteres)}`));
  }

  async listerInstallations(): Promise<readonly InstallationMortalite[]> {
    const installations = await this.http.lire<readonly InstallationDto[]>("/api/v1/installations");
    return installations.filter((installation) => installation.estActive)
      .map((installation) => ({ id: installation.id, code: installation.code, nom: installation.nom }));
  }

  async listerAgents(): Promise<readonly ValeurLibellee[]> {
    return (await this.http.lire<ParametresAlerteDto>("/api/v1/alertes/parametres")).agents.map(versValeur);
  }

  async listerProgrammes(): Promise<readonly ValeurLibellee[]> {
    return (await this.http.lire<ParametresSurveillanceDto>("/api/v1/surveillance/parametres")).valeurs.programmes.map(versValeur);
  }
}
