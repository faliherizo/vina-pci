import assert from "node:assert/strict";
import { createServer } from "node:net";
import { after, test } from "node:test";
import { accuse, decadrer, encadrer } from "../src/hl7.js";
import { envoyerMllp } from "../src/mllp.js";

const serveurs = [];
after(() => serveurs.forEach((serveur) => serveur.close()));

/** Écouteur MLLP d'essai : `repondre` décide de ce que reçoit le client. */
function ecouteur(repondre) {
  const serveur = createServer((connexion) => {
    let tampon = "";
    connexion.on("data", (morceau) => {
      tampon += morceau.toString("utf8");
      const message = decadrer(tampon);
      if (message !== undefined) repondre(connexion, message);
    });
  });
  serveurs.push(serveur);
  return new Promise((resoudre) => serveur.listen(0, "127.0.0.1", () => resoudre(serveur.address().port)));
}

const MESSAGE = "MSH|^~\\&|ECLINIBASE|E2E|PCI|SQO|20261205||ADT^A01|C-7|P|2.5\r";

test("envoie la trame et rend l'accusé, même reçu en deux morceaux", async () => {
  // Arrange
  const port = await ecouteur((connexion, message) => {
    const trame = encadrer(accuse(message, "AA", "20261205"));
    connexion.write(trame.slice(0, 10));
    setTimeout(() => connexion.write(trame.slice(10)), 20);
  });

  // Act
  const reponse = await envoyerMllp({ hote: "127.0.0.1", port, message: MESSAGE });

  // Assert
  assert.match(reponse, /\rMSA\|AA\|C-7\r$/);
});

test("une connexion fermée sans accusé est une erreur", async () => {
  // Arrange
  const port = await ecouteur((connexion) => connexion.end());

  // Act & Assert
  await assert.rejects(envoyerMllp({ hote: "127.0.0.1", port, message: MESSAGE }), /Connexion fermée sans accusé/);
});

test("un écouteur muet fait échouer l'envoi au délai", async () => {
  // Arrange
  const port = await ecouteur(() => {});

  // Act & Assert
  await assert.rejects(envoyerMllp({ hote: "127.0.0.1", port, message: MESSAGE, delai: 50 }), /Aucun accusé en 50 ms/);
});

test("un port fermé est une erreur de connexion", async () => {
  // Arrange
  const port = await ecouteur(() => {});
  serveurs.at(-1).close();

  // Act & Assert
  await assert.rejects(envoyerMllp({ hote: "127.0.0.1", port, message: MESSAGE }), /ECONNREFUSED/);
});
