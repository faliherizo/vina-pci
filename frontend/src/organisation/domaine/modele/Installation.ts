/** Installation du tenant (MT-03) : un lieu de soins, ouvert le premier jour, fermé à partir de `activeAu`. */
export interface Installation {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
  readonly activeDu: string;
  readonly activeAu: string | null;
  readonly estActive: boolean;
}

/** Unité de soins rattachée à une installation. */
export interface Unite {
  readonly id: string;
  readonly installationId: string;
  readonly code: string;
  readonly nom: string;
}

/** Saisie commune à une installation et à une unité. */
export interface NouvelleStructure {
  readonly code: string;
  readonly nom: string;
}

/** `activeDu` vide : l'installation ouvre aujourd'hui (date du serveur). */
export interface NouvelleInstallation extends NouvelleStructure {
  readonly activeDu: string;
}

/** Une installation se ferme une seule fois. */
export function peutEtreFermee(installation: Installation): boolean {
  return installation.activeAu === null;
}
