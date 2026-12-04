import type { ChampCsv, DescriptionCsv, EvenementHl7 } from "../modele/Integration";

/** Champs d'un mouvement, dans l'ordre d'affichage ; les quatre premiers sont obligatoires (type d'admission : ST-33, PV1-4). */
export const CHAMPS_CSV: readonly ChampCsv[] = ["EVENEMENT", "MOMENT", "DOSSIER", "VISITE", "NAM", "NOM", "PRENOM", "NAISSANCE", "SEXE",
  "UNITE", "TYPE_ADMISSION", "CONTROLE"];

export const CHAMPS_CSV_REQUIS: readonly ChampCsv[] = ["EVENEMENT", "MOMENT", "DOSSIER", "VISITE"];

export const EVENEMENTS_HL7: readonly EvenementHl7[] = ["A01", "A02", "A03", "A08", "A12", "A13"];

/** Séparateurs admis par le serveur, par leur nom affichable. */
export const SEPARATEURS_CSV = { virgule: ",", pointVirgule: ";", tabulation: "\t", barre: "|" } as const;

/** Encodages proposés à la lecture du fichier dans le navigateur (Q-86). */
export const ENCODAGES_CSV = ["utf-8", "windows-1252"] as const;

/**
 * Valeurs proposées : virgule, formats ISO. Les colonnes sont proposées sous le nom du champ en minuscules et les valeurs d'événement
 * sous leur code HL7, à corriger d'après le fichier.
 */
export const DESCRIPTION_CSV_PROPOSEE: Pick<DescriptionCsv, "separateur" | "formatMoment" | "formatNaissance"> = {
  separateur: ",",
  formatMoment: "yyyy-MM-dd HH:mm",
  formatNaissance: "yyyy-MM-dd",
};

function texte(donnees: FormData, nom: string): string {
  const valeur = donnees.get(nom);
  return typeof valeur === "string" ? valeur.trim() : "";
}

/** Entrées non vides d'une famille de champs du formulaire (`colonne.X`, `evenement.X`). */
function famille<C extends string>(donnees: FormData, prefixe: string, cles: readonly C[]): Partial<Record<C, string>> {
  const entrees: [C, string][] = cles.map((cle) => [cle, texte(donnees, `${prefixe}.${cle}`)]);
  return Object.fromEntries(entrees.filter(([, valeur]) => valeur !== "")) as Partial<Record<C, string>>;
}

/** Description saisie dans le formulaire de chargement. */
export function descriptionSaisie(donnees: FormData): DescriptionCsv {
  return { separateur: texte(donnees, "separateur"), colonnes: famille(donnees, "colonne", CHAMPS_CSV),
    evenements: famille(donnees, "evenement", EVENEMENTS_HL7), formatMoment: texte(donnees, "description.formatMoment"),
    formatNaissance: texte(donnees, "description.formatNaissance") };
}
