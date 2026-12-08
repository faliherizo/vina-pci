import { describe, it } from "node:test";
import assert from "node:assert/strict";
import { readdir, readFile } from "node:fs/promises";
import { fileURLToPath } from "node:url";

const WORKFLOWS = fileURLToPath(new URL("../../.github/workflows/", import.meta.url));

async function workflows() {
  const fichiers = (await readdir(WORKFLOWS)).filter((nom) => nom.endsWith(".yml"));
  return Promise.all(fichiers.map(async (nom) => ({ nom, texte: await readFile(`${WORKFLOWS}${nom}`, "utf8") })));
}

describe("organisation de la chaîne (ADR 0057, CA-1)", () => {
  it("l'orchestrateur n'exécute rien lui-même : chaque job appelle une étape", async () => {
    // Arrange
    const texte = await readFile(`${WORKFLOWS}livraison.yml`, "utf8");

    // Act
    const instructions = texte.split("\n").filter((ligne) => /^\s+(steps|run|runs-on):/u.test(ligne));
    const appels = [...texte.matchAll(/^\s+uses: \.\/\.github\/workflows\/(etape-[a-z-]+\.yml)$/gmu)].map((appel) => appel[1]);

    // Assert
    assert.deepEqual(instructions, []);
    assert.ok(appels.length >= 12, `étapes appelées : ${appels.join(", ")}`);
  });

  it("chaque étape appelée existe dans son propre fichier, appelable comme gabarit", async () => {
    // Arrange
    const tous = await workflows();
    const orchestrateur = tous.find(({ nom }) => nom === "livraison.yml").texte;

    // Act
    const appels = new Set([...orchestrateur.matchAll(/uses: \.\/\.github\/workflows\/(etape-[a-z-]+\.yml)/gu)].map((appel) => appel[1]));
    const sansGabarit = [...appels].filter((nom) => !tous.find((fichier) => fichier.nom === nom)?.texte.includes("workflow_call:"));

    // Assert
    assert.deepEqual(sansGabarit, []);
  });

  it("toute action tierce est épinglée par une empreinte de commit complète", async () => {
    // Arrange
    const tous = await workflows();

    // Act
    const nonEpinglees = tous.flatMap(({ nom, texte }) => [...texte.matchAll(/uses: ([^\s.][^\s@]*)@(\S+)/gu)]
      .filter(([, , version]) => !/^[0-9a-f]{40}$/u.test(version))
      .map(([, action, version]) => `${nom} : ${action}@${version}`));

    // Assert
    assert.deepEqual(nonEpinglees, []);
  });

  it("aucun workflow n'accorde de permission d'écriture par défaut", async () => {
    // Arrange
    const tous = await workflows();

    // Act
    const sansDefaut = tous.filter(({ texte }) => !/^permissions:\n {2}contents: read$/mu.test(texte)).map(({ nom }) => nom);

    // Assert
    assert.deepEqual(sansDefaut, []);
  });
});
