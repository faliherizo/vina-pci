import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { PatientGateway } from "../../application/port/PatientGateway";
import type { CriteresRecherche, FichePatient, LibellesType, PagePatients } from "../../domaine/modele/Patient";
import type { PagePatientsDto, PatientDto, ValeurDemasqueeDto } from "../dto/PatientDto";
import { versDemandeRecherche, versFichePatient, versPagePatients } from "../mappeur/mappeurPatient";

const PATIENTS = "/api/v1/patients";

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
}
