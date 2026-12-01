import type { Connecteur, Ecouteur, MessageEnException, NouveauConnecteur } from "../../domaine/modele/Integration";
import type { ConnecteurDto, EcouteurDto, MessageDto } from "../dto/IntegrationDto";

export function versConnecteur(dto: ConnecteurDto): Connecteur {
  return { id: dto.id, code: dto.code, nom: dto.nom, systemeSource: dto.systemeSource, installationId: dto.installationId,
    typeDossier: dto.typeDossier, typeProvincial: dto.typeProvincial ?? null, estInstallationParMessage: dto.installationParMessage ?? false,
    estActif: dto.actif };
}

/** Un message en exception porte toujours un motif ; « inconnu » ne devrait jamais s'afficher. */
export function versMessage(dto: MessageDto): MessageEnException {
  return { id: dto.id, connecteurId: dto.connecteurId, controle: dto.controle, evenement: dto.evenement,
    motif: dto.motif ?? "integration.motif-inconnu", recuLe: dto.recuLe };
}

const CHAMPS = ["code", "nom", "systemeSource", "installationId", "typeDossier", "typeProvincial"] as const;

/** Champs vides absents du corps : le serveur rapporte chaque champ requis manquant ; le flux consolidé n'est transmis que choisi. */
export function versDemandeConnecteur(nouveau: NouveauConnecteur): Record<string, string | boolean> {
  const champs = Object.fromEntries(CHAMPS.map((champ): [string, string] => [champ, nouveau[champ].trim()])
    .filter(([, valeur]) => valeur !== ""));
  return nouveau.estInstallationParMessage ? { ...champs, installationParMessage: true } : champs;
}

export function versEcouteur(dto: EcouteurDto): Ecouteur {
  return { connecteur: dto.connecteur, port: dto.port, estChiffre: dto.chiffre, estMutuel: dto.mutuel, estALEcoute: dto.aLEcoute,
    connexionsActives: dto.connexionsActives, dernierMessage: dto.dernierMessage ?? null };
}
