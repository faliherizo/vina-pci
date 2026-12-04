import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import type { SurveillanceGateway } from "../../application/port/SurveillanceGateway";
import type {
  AcquisitionCas, ChoixDecision, Critere, Definition, DetailCas, InstallationCas, NouvelleDefinition, PageCas, ParametresSurveillance,
  JeuReference, SaisieCas, Simulation, Transition,
} from "../../domaine/modele/Surveillance";
import type {
  DefinitionDto, DetailCasDto, IdentifiantCreeDto, InstallationDto, NumeroVersionDto, PageCasDto, ParametresSurveillanceDto,
  SeuilNosocomialDto, SimulationDto,
} from "../dto/SurveillanceDto";
import {
  versCas, versDefinition, versDemandeCriteres, versDemandeDecision, versDemandeDefinition, versDemandeSaisie, versDetailCas,
  versParametres,
} from "../mappeur/mappeurSurveillance";
import { TAILLE_PAGE } from "../../../commun/domaine/regle/pagination";

const SURVEILLANCE = "/api/v1/surveillance";
const CAS = `${SURVEILLANCE}/cas`;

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

  async lireSeuilNosocomial(): Promise<number | null> {
    return (await this.http.lire<SeuilNosocomialDto>(`${SURVEILLANCE}/parametres/acquisition`)).seuilHeures ?? null;
  }

  async definirSeuilNosocomial(heures: string): Promise<void> {
    await this.http.envoyer<unknown>(`${SURVEILLANCE}/parametres/acquisition`, heures === "" ? {} : { seuilHeures: Number(heures) });
  }

  async designer(catalogueProgrammes: string | null): Promise<void> {
    await this.http.envoyer<unknown>(`${SURVEILLANCE}/parametres`,
      catalogueProgrammes === null ? {} : { catalogueProgrammesId: catalogueProgrammes });
  }

  async designerCataloguesWorkflow(etats: string | null, motifs: string | null): Promise<void> {
    await this.http.envoyer<unknown>(`${SURVEILLANCE}/parametres/workflow/catalogues`, {
      ...(etats === null ? {} : { catalogueEtatsId: etats }), ...(motifs === null ? {} : { catalogueMotifsId: motifs }) });
  }

  async definirRegles(etatInitial: string, transitions: readonly Transition[]): Promise<void> {
    await this.http.envoyer<unknown>(`${SURVEILLANCE}/parametres/workflow/regles`,
      { ...(etatInitial === "" ? {} : { etatInitialId: etatInitial }), transitions });
  }

  async listerCas(page: number, patient: string | null, acquisition: AcquisitionCas | null = null): Promise<PageCas> {
    const filtre = (patient === null ? "" : `&patientId=${encodeURIComponent(patient)}`)
      + (acquisition === null ? "" : `&acquisition=${acquisition}`);
    const dto = await this.http.lire<PageCasDto>(`${CAS}?page=${String(page)}&taille=${String(TAILLE_PAGE)}${filtre}`);
    return { elements: dto.elements.map(versCas), page: dto.page, totalPages: dto.totalPages, total: dto.total };
  }

  async lireCas(id: string): Promise<DetailCas> {
    return versDetailCas(await this.http.lire<DetailCasDto>(`${CAS}/${encodeURIComponent(id)}`));
  }

  async declarerCas(patient: string, saisie: SaisieCas): Promise<string> {
    return (await this.http.envoyer<IdentifiantCreeDto>(CAS, { patientId: patient, ...versDemandeSaisie(saisie) })).id;
  }

  async corrigerCas(id: string, version: number, saisie: SaisieCas): Promise<void> {
    await this.http.envoyer<unknown>(`${CAS}/${encodeURIComponent(id)}/correction`, { version, ...versDemandeSaisie(saisie) });
  }

  async deciderCas(id: string, version: number, choix: ChoixDecision): Promise<void> {
    await this.http.envoyer<unknown>(`${CAS}/${encodeURIComponent(id)}/decisions`, versDemandeDecision(version, choix));
  }

  /** Le jeu est un document de l'éditeur : son absence (404) n'est pas une erreur pour l'écran. */
  async lireJeuReference(): Promise<JeuReference | null> {
    try {
      return await this.http.lire<JeuReference>(`${SURVEILLANCE}/jeu-reference`);
    } catch (erreur) {
      if (erreur instanceof ErreurApi && erreur.statut === 404) return null;
      throw erreur;
    }
  }

  async importerJeuReference(): Promise<number> {
    return (await this.http.envoyer<{ readonly brouillons: number }>(`${SURVEILLANCE}/jeu-reference/import`, {})).brouillons;
  }

  async listerInstallations(): Promise<readonly InstallationCas[]> {
    const installations = await this.http.lire<readonly InstallationDto[]>("/api/v1/installations");
    return installations.filter((installation) => installation.estActive)
      .map((installation) => ({ id: installation.id, code: installation.code, nom: installation.nom }));
  }
}
