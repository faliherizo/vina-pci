export type StatutLocataire = "ACTIF" | "SUSPENDU";

/** Tenant du registre de la plateforme (MT-01). */
export interface Locataire {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
  readonly languesActives: readonly string[];
  readonly fuseauHoraire: string;
  readonly administrateurInitial: string;
  readonly statut: StatutLocataire;
  readonly motifSuspension: string | null;
}

export interface PageLocataires {
  readonly elements: readonly Locataire[];
  readonly page: number;
  readonly totalPages: number;
  readonly total: number;
}

export interface NouveauLocataire {
  readonly code: string;
  readonly nom: string;
  readonly languesActives: readonly string[];
  readonly fuseauHoraire: string;
  readonly administrateurInitial: string;
}

/** Attestation de destruction (MT-09 b) : décompte par table, total, empreinte SHA-256, expiration des sauvegardes. */
export interface AttestationDestruction {
  readonly approbateur: string;
  readonly executeeLe: string;
  readonly decompte: Readonly<Record<string, number>>;
  readonly total: number;
  readonly sauvegardesExpirentLe: string;
  readonly empreinte: string;
}

/** Demande de destruction et, une fois exécutée, son attestation. */
export interface Destruction {
  readonly demandeur: string;
  readonly motif: string;
  readonly demandeeLe: string;
  readonly attestation: AttestationDestruction | null;
}

/** Module fonctionnel d'un tenant (MT-10 a) : code, appartenance au socle (jamais désactivable), état, modules requis. */
export interface ModuleLocataire {
  readonly code: string;
  readonly estSocle: boolean;
  readonly estActif: boolean;
  readonly dependances: readonly string[];
}

/** Module de la plateforme (MT-10 b) : socle toujours compris, modules requis ; sert à composer une offre. */
export interface ModulePlateforme {
  readonly code: string;
  readonly estSocle: boolean;
  readonly dependances: readonly string[];
}

/** Contenu modifiable d'une offre (MT-10 b) ; plafond `null` : aucune limite ; licences `null` : non saisies. */
export interface ContenuOffre {
  readonly nom: string;
  readonly modulesInclus: readonly string[];
  readonly modulesOptionnels: readonly string[];
  readonly licencesIncluses: number | null;
  readonly plafondLicences: number | null;
}

export interface NouvelleOffre extends ContenuOffre {
  readonly code: string;
}

/** Offre du catalogue de la plateforme (MT-10 b). */
export interface Offre extends NouvelleOffre {
  readonly id: string;
  readonly licencesIncluses: number;
}

/** Abonnement d'un tenant (MT-10 b) : offre souscrite (`null` s'il n'en a pas) et licences nommées utilisées. */
export interface Abonnement {
  readonly offre: Offre | null;
  readonly licencesActives: number;
}

/** Place d'un module dans une offre. */
export type PlaceModule = "aucune" | "inclus" | "optionnel";
