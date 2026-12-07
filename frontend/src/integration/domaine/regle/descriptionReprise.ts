import type { ChampReprise, DescriptionReprise, NatureReprise } from "../modele/Integration";

/** Natures reprises du système maison, dans l'ordre de chargement conseillé (portages d'abord, ST-28 ; cas après l'ADT, ST-49 ; éclosions, ST-50). */
export const NATURES_REPRISE: readonly NatureReprise[] = ["PORTAGE", "PRECAUTION", "CAS", "ECLOSION"];

/** Natures qui ne désignent aucun patient (ST-50) : la reprise ne demande pas de type d'identifiant. */
export const NATURES_SANS_PATIENT: readonly NatureReprise[] = ["ECLOSION"];

/** Vrai si la reprise de cette nature rapproche des patients, donc exige un type d'identifiant. */
export function exigeTypeIdentifiant(nature: NatureReprise): boolean {
  return !NATURES_SANS_PATIENT.includes(nature);
}

/**
 * Données de chaque nature, dans l'ordre de son gabarit (ST-47 à ST-50), puis, pour les portages et les précautions, l'identité
 * facultative de l'usager (ST-53) : hors gabarit, elle permet de créer le dossier d'un usager absent de la plateforme.
 */
export const CHAMPS_REPRISE: Readonly<Record<NatureReprise, readonly ChampReprise[]>> = {
  PORTAGE: ["IDENTIFIANT", "AGENT", "DEBUT", "FIN", "MOTIF_FIN", "NOM", "PRENOM", "NAISSANCE", "NOTES", "PRELEVEMENT", "RESULTAT"],
  PRECAUTION: ["IDENTIFIANT", "INSTALLATION", "TYPE", "MOTIF", "DEBUT", "FIN", "MOTIF_LEVEE", "NOM", "PRENOM", "NAISSANCE", "NOTES", "PRELEVEMENT",
    "RESULTAT"],
  CAS: ["IDENTIFIANT", "INSTALLATION", "PROGRAMME", "ETAT", "DEBUT"],
  ECLOSION: ["NUMERO", "INSTALLATIONS", "CATEGORIE", "AGENT", "MESURES", "DEBUT", "CLOTURE"],
};

/**
 * Données obligatoires de chaque nature ; la fin et son motif décrivent une levée ; un cas repris n'a que des données obligatoires ; une
 * éclosion sans clôture est ouverte, son agent et ses mesures sont facultatifs.
 */
export const CHAMPS_REPRISE_REQUIS: Readonly<Record<NatureReprise, readonly ChampReprise[]>> = {
  PORTAGE: ["IDENTIFIANT", "AGENT", "DEBUT"],
  PRECAUTION: ["IDENTIFIANT", "INSTALLATION", "TYPE", "MOTIF", "DEBUT"],
  CAS: ["IDENTIFIANT", "INSTALLATION", "PROGRAMME", "ETAT", "DEBUT"],
  ECLOSION: ["NUMERO", "INSTALLATIONS", "CATEGORIE", "DEBUT"],
};

type GabaritReprise = DescriptionReprise & { readonly colonnes: Readonly<Partial<Record<ChampReprise, string>>> };

/** Colonnes et format du gabarit publié de chaque nature : proposés au pilote, à corriger d'après son fichier. */
export const GABARITS_REPRISE: Readonly<Record<NatureReprise, GabaritReprise>> = {
  PORTAGE: {
    separateur: ",",
    colonnes: { IDENTIFIANT: "identifiant", AGENT: "agent", DEBUT: "debut", FIN: "fin", MOTIF_FIN: "motif_fin" },
    formatDate: "yyyy-MM-dd",
  },
  PRECAUTION: {
    separateur: ",",
    colonnes: { IDENTIFIANT: "identifiant", INSTALLATION: "installation", TYPE: "type", MOTIF: "motif", DEBUT: "debut", FIN: "fin",
      MOTIF_LEVEE: "motif_levee" },
    formatDate: "yyyy-MM-dd HH:mm",
  },
  CAS: {
    separateur: ",",
    colonnes: { IDENTIFIANT: "identifiant", INSTALLATION: "installation", PROGRAMME: "programme", ETAT: "etat", DEBUT: "debut" },
    formatDate: "yyyy-MM-dd",
  },
  ECLOSION: {
    separateur: ",",
    colonnes: { NUMERO: "numero", INSTALLATIONS: "installations", CATEGORIE: "categorie", AGENT: "agent", MESURES: "mesures",
      DEBUT: "debut", CLOTURE: "cloture" },
    formatDate: "yyyy-MM-dd",
  },
};

/** Colonne que le gabarit de la nature donne à cette donnée ; vide pour une donnée étrangère à la nature. */
export function colonneDuGabarit(nature: NatureReprise, champ: ChampReprise): string {
  return GABARITS_REPRISE[nature].colonnes[champ] ?? "";
}

function texte(donnees: FormData, nom: string): string {
  const valeur = donnees.get(nom);
  return typeof valeur === "string" ? valeur.trim() : "";
}

/** Description saisie dans la modale pour cette nature : les colonnes laissées vides ne sont pas transmises. */
export function descriptionRepriseSaisie(donnees: FormData, nature: NatureReprise): DescriptionReprise {
  const entrees: [ChampReprise, string][] = CHAMPS_REPRISE[nature].map((champ) => [champ, texte(donnees, `colonne.${champ}`)]);
  return { separateur: texte(donnees, "description.separateur"),
    colonnes: Object.fromEntries(entrees.filter(([, colonne]) => colonne !== "")),
    formatDate: texte(donnees, "description.formatDate") };
}
