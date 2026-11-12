import type { Critere, Definition, Version } from "../modele/Surveillance";

/** Critères saisis : un critère par famille renseignée (organismes, spécimens, délai) ; aucun si rien n'est saisi. */
/** Critère d'exposition saisi (ST-03 bis) : types cochés, durée minimale et délai depuis le retrait, en heures. */
export interface SaisieExposition {
  readonly types: readonly string[];
  readonly heures: string;
  readonly heuresRetrait: string;
}

export function composerCriteres(organismes: readonly string[], specimens: readonly string[], heures: string,
  exposition: SaisieExposition = { types: [], heures: "", heuresRetrait: "" }): readonly Critere[] {
  return [
    ...(organismes.length > 0 ? [{ type: "ORGANISME" as const, valeurs: organismes, heures: null }] : []),
    ...(specimens.length > 0 ? [{ type: "SPECIMEN" as const, valeurs: specimens, heures: null }] : []),
    ...(heures.trim() === "" ? [] : [{ type: "DELAI_ADMISSION" as const, valeurs: [], heures: Number(heures) }]),
    ...(exposition.types.length > 0 ? [{ type: "EXPOSITION" as const, valeurs: exposition.types, heures: Number(exposition.heures),
      heuresRetrait: Number(exposition.heuresRetrait) }] : []),
  ];
}

/** Dernière version publiée, s'il y en a une. */
export function versionPubliee(definition: Definition): Version | undefined {
  return definition.versions.findLast((version) => version.effetDu !== null);
}

/** Brouillon en cours (toujours la dernière version), s'il y en a un. */
export function brouillon(definition: Definition): Version | undefined {
  const derniere = definition.versions.at(-1);
  return derniere?.effetDu === null ? derniere : undefined;
}
