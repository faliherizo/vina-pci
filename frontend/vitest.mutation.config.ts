import { defineConfig, mergeConfig } from "vitest/config";
import configuration from "./vite.config";

/**
 * Configuration Vitest du seul tir de mutation (Stryker). Les tests qui lisent le texte source des écrans y sont écartés : Stryker
 * instrumente ce texte (`stryMutAct_…`), ils échoueraient sans qu'aucun mutant soit en cause et ne tueraient aucun mutant. Ils restent
 * exécutés par `npm run verifier`, comme les tests de structure que PIT écarte côté serveur.
 */
export default defineConfig((environnement) =>
  mergeConfig(configuration(environnement), {
    test: { exclude: ["src/test/paginationDesTableaux.test.ts", "**/node_modules/**"] },
  }),
);
