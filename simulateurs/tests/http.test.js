import assert from "node:assert/strict";
import { after, before, test } from "node:test";
import { DestinatairesSimules, TYPE_CONTENU } from "../src/destinataires.js";
import { creerServeur } from "../src/http.js";

let serveur;
let base;
before(async () => {
  serveur = creerServeur(new DestinatairesSimules({ jeton: "secret-essai" }));
  await new Promise((resoudre) => serveur.listen(0, "127.0.0.1", resoudre));
  base = `http://127.0.0.1:${serveur.address().port}`;
});
after(() => serveur.close());

const ORU = ["MSH|^~\\&|PCI|PCI|SI-SPIN|ESV2|20261205120000||ORU^R01|C-1|P|2.5", "PID|1||D-1^^^I^MR||||19800101|F", "OBR|1|cas-1",
  "OBX|1|ST|PROGRAMME||BAC||||||F", "OBX|4|ST|ETAT||CONFIRME||||||F"].join("\r");

test("répond en HTTP par un accusé HL7, sans cache", async () => {
  // Act
  const reponse = await fetch(`${base}/si-spin`, { method: "POST", body: ORU,
    headers: { "Content-Type": TYPE_CONTENU, Authorization: "Bearer secret-essai" } });

  // Assert
  assert.equal(reponse.status, 200);
  assert.equal(reponse.headers.get("content-type"), TYPE_CONTENU);
  assert.equal(reponse.headers.get("cache-control"), "no-store");
  assert.match(await reponse.text(), /\rMSA\|AA\|C-1\r$/);
});

test("rend le journal d'essai en JSON", async () => {
  // Act
  const reponse = await fetch(`${base}/_essai/journal`);

  // Assert
  assert.equal(reponse.headers.get("content-type"), "application/json; charset=utf-8");
  assert.ok(Array.isArray((await reponse.json()).elements));
});

test("une réponse sans corps (réinitialisation) n'a pas de type de contenu", async () => {
  // Act
  const reponse = await fetch(`${base}/_essai/reinitialiser`, { method: "POST" });

  // Assert
  assert.equal(reponse.status, 204);
  assert.equal(reponse.headers.get("content-type"), null);
});

test("un corps trop grand est refusé (413)", async () => {
  // Act
  const reponse = await fetch(`${base}/si-spin`, { method: "POST", body: "x".repeat(70_000), headers: { "Content-Type": TYPE_CONTENU } });

  // Assert
  assert.equal(reponse.status, 413);
});

test("une erreur imprévue donne 400 sans détail", async () => {
  // Arrange
  const fragile = creerServeur({ traiter: () => { throw new Error("imprévu"); } });
  await new Promise((resoudre) => fragile.listen(0, "127.0.0.1", resoudre));

  // Act
  const reponse = await fetch(`http://127.0.0.1:${fragile.address().port}/sante`);

  // Assert
  fragile.close();
  assert.equal(reponse.status, 400);
  assert.equal(await reponse.text(), "");
});
