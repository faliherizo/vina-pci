import type {
  Installation, NouvelleInstallation, ParametresOrganisation, TypeInstallation, Unite,
} from "../../domaine/modele/Installation";
import type { InstallationDto } from "../dto/InstallationDto";
import type { ParametresOrganisationDto } from "../dto/ParametresOrganisationDto";
import type { TypeInstallationDto } from "../dto/TypeInstallationDto";
import type { UniteDto } from "../dto/UniteDto";

/** Un `activeAu` ou un `typeId` absent du JSON devient `null`. */
export function versInstallation(dto: InstallationDto): Installation {
  return { id: dto.id, code: dto.code, nom: dto.nom, activeDu: dto.activeDu, activeAu: dto.activeAu ?? null, estActive: dto.estActive,
    typeId: dto.typeId ?? null };
}

/** Une date d'ouverture ou un type vides ne sont pas envoyés : le serveur retient sa date du jour, et aucun type. */
export function versDemandeInstallation(nouvelle: NouvelleInstallation): Record<string, string> {
  return {
    code: nouvelle.code,
    nom: nouvelle.nom,
    ...(nouvelle.activeDu === "" ? {} : { activeDu: nouvelle.activeDu }),
    ...(nouvelle.typeId === "" ? {} : { typeId: nouvelle.typeId }),
  };
}

export function versTypeInstallation(dto: TypeInstallationDto): TypeInstallation {
  return { id: dto.id, code: dto.code, libelles: dto.libelles, estEnVigueur: dto.estEnVigueur };
}

/** Une désignation absente du JSON devient `null`. */
export function versParametres(dto: ParametresOrganisationDto): ParametresOrganisation {
  return { catalogueTypesInstallationId: dto.catalogueTypesInstallationId ?? null, catalogueClientelesId: dto.catalogueClientelesId ?? null,
    catalogues: dto.catalogues };
}

/** Une clientèle absente du JSON devient `null`. */
export function versUnite(dto: UniteDto): Unite {
  return { id: dto.id, installationId: dto.installationId, code: dto.code, nom: dto.nom, clienteleId: dto.clienteleId ?? null };
}
