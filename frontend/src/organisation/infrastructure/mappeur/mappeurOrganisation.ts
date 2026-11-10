import type { Installation, NouvelleInstallation } from "../../domaine/modele/Installation";
import type { InstallationDto } from "../dto/InstallationDto";

/** Un `activeAu` absent du JSON (installation ouverte) devient `null`. */
export function versInstallation(dto: InstallationDto): Installation {
  return { id: dto.id, code: dto.code, nom: dto.nom, activeDu: dto.activeDu, activeAu: dto.activeAu ?? null, estActive: dto.estActive };
}

/** Une date d'ouverture vide n'est pas envoyée : le serveur retient sa propre date du jour. */
export function versDemandeInstallation(nouvelle: NouvelleInstallation): Record<string, string> {
  const demande = { code: nouvelle.code, nom: nouvelle.nom };
  return nouvelle.activeDu === "" ? demande : { ...demande, activeDu: nouvelle.activeDu };
}
