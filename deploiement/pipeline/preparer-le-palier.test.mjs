import { describe, it } from "node:test";
import assert from "node:assert/strict";
import { execFile } from "node:child_process";
import { mkdtemp, readFile, stat, writeFile, mkdir } from "node:fs/promises";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { fileURLToPath } from "node:url";
import { COMPTES_DEMONSTRATION } from "./ovh.mjs";

const SCRIPT = fileURLToPath(new URL("../ovh/preparer-le-palier.sh", import.meta.url));

function preparer(...args) {
  return new Promise((resoudre) => {
    execFile("bash", [SCRIPT, ...args], (erreur, stdout, stderr) => resoudre({ code: erreur?.code ?? 0, stdout, stderr }));
  });
}

async function repertoireVide() {
  return join(await mkdtemp(join(tmpdir(), "pci-palier-")), "pci-dev");
}

describe("preparer-le-palier.sh", () => {
  it("tire chaque secret sur place, dans un .env privé (600) d'un répertoire privé (700)", async () => {
    // Arrange
    const repertoire = await repertoireVide();

    // Act
    const { code } = await preparer(repertoire, "pci.vinaitsolution.com", "pci-dev");

    // Assert
    assert.equal(code, 0);
    const env = await readFile(join(repertoire, ".env"), "utf8");
    assert.match(env, /^PCI_DOMAINE=pci\.vinaitsolution\.com$/mu);
    assert.match(env, /^PCI_PROJET=pci-dev$/mu);
    assert.match(env, /^PCI_DB_MOT_DE_PASSE=[0-9a-f]{64}$/mu);
    assert.match(env, /^PCI_CHIFFREMENT_CLE_MAITRESSE=[A-Za-z0-9+/]{43}=$/mu);
    assert.match(env, /^PCI_LIQUIBASE_CONTEXTES=production,demo$/mu);
    assert.match(env, /^PCI_DEMO_MDP_OPERATEUR=[0-9a-f]{20}$/mu);
    assert.match(env, /^PCI_DEMO_MDP_APPROBATRICE=[0-9a-f]{20}$/mu);
    assert.match(env, /^PCI_DEMO_MDP_ADMINISTRATRICE=[0-9a-f]{20}$/mu);
    assert.equal(env.match(/^PCI_DEMO_MDP_[A-Z]+=[0-9a-f]{20}$/gmu).length, COMPTES_DEMONSTRATION.length);
    assert.equal((await stat(join(repertoire, ".env"))).mode & 0o777, 0o600);
    assert.equal((await stat(repertoire)).mode & 0o777, 0o700);
    assert.equal((await stat(join(repertoire, "initdb"))).mode & 0o777, 0o755);
    assert.equal((await stat(join(repertoire, "keycloak"))).mode & 0o777, 0o755);
    assert.equal((await stat(join(repertoire, "amorcage"))).mode & 0o777, 0o755);
  });

  it("deux paliers ne partagent aucun secret", async () => {
    // Arrange
    const premier = await repertoireVide();
    const second = await repertoireVide();
    await preparer(premier, "pci.vinaitsolution.com");

    // Act
    await preparer(second, "pci.vinaitsolution.com");

    // Assert
    const secret = async (repertoire) => /^PCI_DB_PROPRIETAIRE_MOT_DE_PASSE=(.+)$/mu.exec(await readFile(join(repertoire, ".env"), "utf8"))[1];
    assert.notEqual(await secret(premier), await secret(second));
  });

  it("refuse d'écraser un palier déjà préparé", async () => {
    // Arrange
    const repertoire = await repertoireVide();
    await mkdir(repertoire, { recursive: true });
    await writeFile(join(repertoire, ".env"), "PCI_DB_MOT_DE_PASSE=existant\n");

    // Act
    const { code, stderr } = await preparer(repertoire, "pci.vinaitsolution.com");

    // Assert
    assert.equal(code, 73);
    assert.match(stderr, /déjà préparé/u);
    assert.equal(await readFile(join(repertoire, ".env"), "utf8"), "PCI_DB_MOT_DE_PASSE=existant\n");
  });

  it("refuse un domaine hors norme", async () => {
    // Arrange
    const repertoire = await repertoireVide();

    // Act
    const { code } = await preparer(repertoire, "pci.vina;id");

    // Assert
    assert.equal(code, 65);
  });

  it("refuse un projet hors norme", async () => {
    // Arrange
    const repertoire = await repertoireVide();

    // Act
    const { code } = await preparer(repertoire, "pci.vinaitsolution.com", "PCI DEV");

    // Assert
    assert.equal(code, 65);
  });

  it("exige le répertoire et le domaine", async () => {
    // Act
    const { code, stderr } = await preparer("~/pci-dev");

    // Assert
    assert.equal(code, 64);
    assert.match(stderr, /^usage/u);
  });
});
