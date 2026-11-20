import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { PatientGateway } from "../../application/port/PatientGateway";
import type { CriteresRecherche, FichePatient, LibellesType, PagePatients, ParametresPatient } from "../../domaine/modele/Patient";
import type { PagePatientsDto, ParametresPatientDto, PatientDto, ValeurDemasqueeDto } from "../dto/PatientDto";
import { versDemandeRecherche, versFichePatient, versPagePatients, versParametresPatient } from "../mappeur/mappeurPatient";

const PATIENTS = "/api/v1/patients";
/** Rôle du catalogue des sexes, désigné dans le référentiel du tenant (ST-13 bis). */
const ROLE_SEXE = "patient.sexe";

export class PatientGatewayHttp implements PatientGateway {
  constructor(private readonly http: ClientHttp) {}

  async rechercher(criteres: CriteresRecherche): Promise<PagePatients> {
    return versPagePatients(await this.http.envoyer<PagePatientsDto>(`${PATIENTS}/recherches`, versDemandeRecherche(criteres)));
  }

  async consulter(id: string): Promise<FichePatient> {
    return versFichePatient(await this.http.lire<PatientDto>(`${PATIENTS}/${encodeURIComponent(id)}`));
  }

  async libellesTypes(): Promise<readonly LibellesType[]> {
    const types = await this.http.lire<readonly LibellesType[]>("/api/v1/referentiels/types-identifiant");
    return types.map((type) => ({ id: type.id, libelles: type.libelles }));
  }

  async demasquer(patient: string, identifiant: string, motif: string): Promise<string> {
    const chemin = `${PATIENTS}/${encodeURIComponent(patient)}/identifiants/${encodeURIComponent(identifiant)}/demasquage`;
    return (await this.http.envoyer<ValeurDemasqueeDto>(chemin, { motif })).valeur;
  }

  async lireParametres(): Promise<ParametresPatient> {
    return versParametresPatient(await this.http.lire<ParametresPatientDto>(`${PATIENTS}/parametres`));
  }

  async designer(catalogueSexes: string | null): Promise<void> {
    await this.http.envoyer<unknown>("/api/v1/referentiels/designations",
      { role: ROLE_SEXE, ...(catalogueSexes === null ? {} : { catalogueId: catalogueSexes }) });
  }
}
