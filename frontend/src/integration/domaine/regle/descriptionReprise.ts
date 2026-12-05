import type { ChampReprise, DescriptionReprise } from "../modele/Integration";

/** Données d'un portage, dans l'ordre du gabarit ; les trois premières sont obligatoires (ST-47). */
export const CHAMPS_REPRISE: readonly ChampReprise[] = ["IDENTIFIANT", "AGENT", "DEBUT", "FIN", "MOTIF_FIN"];

export const CHAMPS_REPRISE_REQUIS: readonly ChampReprise[] = ["IDENTIFIANT", "AGENT", "DEBUT"];

/** Colonnes et format du gabarit publié : proposés au pilote, à corriger d'après son fichier. */
export const GABARIT_REPRISE: DescriptionReprise & { readonly colonnes: Readonly<Record<ChampReprise, string>> } = {
  separateur: ",",
  colonnes: { IDENTIFIANT: "identifiant", AGENT: "agent", DEBUT: "debut", FIN: "fin", MOTIF_FIN: "motif_fin" },
  formatDate: "yyyy-MM-dd",
};

function texte(donnees: FormData, nom: string): string {
  const valeur = donnees.get(nom);
  return typeof valeur === "string" ? valeur.trim() : "";
}

/** Description saisie dans la modale : les colonnes laissées vides ne sont pas transmises. */
export function descriptionRepriseSaisie(donnees: FormData): DescriptionReprise {
  const entrees: [ChampReprise, string][] = CHAMPS_REPRISE.map((champ) => [champ, texte(donnees, `colonne.${champ}`)]);
  return { separateur: texte(donnees, "description.separateur"),
    colonnes: Object.fromEntries(entrees.filter(([, colonne]) => colonne !== "")),
    formatDate: texte(donnees, "description.formatDate") };
}
