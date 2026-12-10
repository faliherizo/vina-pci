import { describe, expect, it } from "vitest";
import enCA from "../commun/i18n/ressources/en-CA.json";
import frCA from "../commun/i18n/ressources/fr-CA.json";

/**
 * Préfixes de permission qui ne sont pas des modules : « securite » regroupe des permissions du module d'audit. Les autres
 * fonctionnalités (ST-69, tenues à jour contre le serveur) sont les modules du catalogue (ADR 0019).
 */
const HORS_MODULES = new Set(["securite"]);

/** Modules sans libellé dans la console (ST-65) : la console afficherait leur code brut. */
function sansLibelle(fonctionnalites: Readonly<Record<string, string>>, modules: Readonly<Record<string, string>>): readonly string[] {
  return Object.keys(fonctionnalites).filter((code) => !HORS_MODULES.has(code) && !Object.hasOwn(modules, code));
}

describe("libellés des modules de la console (ST-65)", () => {
  it.each([["fr-CA", frCA], ["en-CA", enCA]])("nomme en %s chaque module du catalogue", (_langue, ressources) => {
    // Act
    const absents = sansLibelle(ressources.identite.fonctionnalites, ressources.plateforme.module);

    // Assert
    expect(absents).toEqual([]);
  });
});
