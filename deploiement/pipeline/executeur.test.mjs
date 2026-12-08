import { describe, it } from "node:test";
import assert from "node:assert/strict";
import { argumentsSsh, creerExecuteur, executeurSsh } from "./executeur.mjs";
import { LivraisonRefusee } from "./paliers.mjs";

const CONNEXION = { hote: "pci.vinaitsolution.com", utilisateur: "deploy", cle: "/tmp/cle", hotesConnus: "/tmp/hotes" };

describe("argumentsSsh", () => {
  it("n'admet que l'hôte dont l'empreinte est connue, sans question interactive", () => {
    // Act
    const args = argumentsSsh(CONNEXION, "uptime");

    // Assert
    assert.deepEqual(args, ["-i", "/tmp/cle", "-o", "BatchMode=yes", "-o", "IdentitiesOnly=yes", "-o", "StrictHostKeyChecking=yes",
      "-o", "UserKnownHostsFile=/tmp/hotes", "-o", "ConnectTimeout=20", "-o", "ServerAliveInterval=15", "-o", "ServerAliveCountMax=4", "deploy@pci.vinaitsolution.com", "uptime"]);
  });

  it("refuse un hôte qui porterait une option de ssh", () => {
    // Act & Assert
    assert.throws(() => argumentsSsh({ ...CONNEXION, hote: "-oProxyCommand=id" }, "uptime"), LivraisonRefusee);
  });

  it("refuse un utilisateur hors norme", () => {
    // Act & Assert
    assert.throws(() => argumentsSsh({ ...CONNEXION, utilisateur: "root@autre" }, "uptime"), /Utilisateur invalide/u);
  });
});

describe("creerExecuteur", () => {
  const sh = creerExecuteur("sh", (commande) => ["-c", commande]);

  it("rend le code de sortie et la sortie combinée", async () => {
    // Act
    const resultat = await sh({ commande: "echo sortie; echo erreur >&2; exit 5" });

    // Assert
    assert.equal(resultat.code, 5);
    assert.match(resultat.sortie, /sortie/u);
    assert.match(resultat.sortie, /erreur/u);
  });

  it("transmet l'entrée à la commande", async () => {
    // Act
    const resultat = await sh({ commande: "cat", entree: "contenu transmis" });

    // Assert
    assert.deepEqual(resultat, { code: 0, sortie: "contenu transmis" });
  });

  it("rend 127 quand le programme est introuvable", async () => {
    // Arrange
    const absent = creerExecuteur("programme-absent-pci", () => []);

    // Act
    const resultat = await absent({ commande: "" });

    // Assert
    assert.equal(resultat.code, 127);
  });

  it("ignore l'entrée qu'une commande terminée n'a pas lue, et rend son code", async () => {
    // Act
    const resultat = await sh({ commande: "exit 7", entree: "x".repeat(8 * 1024 * 1024) });

    // Assert
    assert.equal(resultat.code, 7);
  });

  it("rend 1 pour un processus tué par un signal", async () => {
    // Act
    const resultat = await sh({ commande: "kill -9 $$" });

    // Assert
    assert.equal(resultat.code, 1);
  });
});

describe("executeurSsh", () => {
  it("valide la connexion dès sa création", () => {
    // Act & Assert
    assert.throws(() => executeurSsh({ ...CONNEXION, hote: "a b" }), LivraisonRefusee);
  });

  it("passe à ssh les arguments de la connexion suivis de la commande", async () => {
    // Arrange
    const executer = executeurSsh(CONNEXION, "echo");

    // Act
    const { sortie } = await executer({ commande: "uptime" });

    // Assert
    assert.equal(sortie.trim(), argumentsSsh(CONNEXION, "uptime").join(" "));
  });
});
