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
