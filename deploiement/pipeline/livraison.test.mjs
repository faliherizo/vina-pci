import { describe, it } from "node:test";
import assert from "node:assert/strict";
import { execFile } from "node:child_process";
import { promisify } from "node:util";
import { fileURLToPath } from "node:url";
import { principal } from "./livraison.mjs";
import { creerManifeste } from "./manifeste.mjs";

const COMMIT = "0123456789abcdef0123456789abcdef01234567";
const REGISTRE = "ghcr.io/faliherizo";
const EMPREINTES = { EMPREINTE_API: `sha256:${"a".repeat(64)}`, EMPREINTE_WEB: `sha256:${"b".repeat(64)}`, EMPREINTE_OIDC: `sha256:${"c".repeat(64)}` };
const OVH = { PCI_OVH_HOTE: "pci.vinaitsolution.com", PCI_OVH_UTILISATEUR: "deploy", PCI_OVH_CLE: "/tmp/cle", PCI_OVH_HOTES_CONNUS: "/tmp/hotes",
  PCI_OVH_REPERTOIRE: "~/pci-dev", PCI_OVH_PROJET: "pci-dev" };

function sortie() {
  const lignes = [];
  return { lignes, ecrire: (ligne) => lignes.push(ligne) };
}

const manifesteJson = () => JSON.stringify(creerManifeste({ version: "1.0.0", registre: REGISTRE,
  empreintes: { api: EMPREINTES.EMPREINTE_API, web: EMPREINTES.EMPREINTE_WEB, oidc: EMPREINTES.EMPREINTE_OIDC } }));

describe("principal — parametres", () => {
  it("écrit la version et l'état de chaque palier pour $GITHUB_OUTPUT", async () => {
    // Arrange
    const { lignes, ecrire } = sortie();

    // Act
    const code = await principal("parametres", { EVENEMENT: "poussee", REFERENCE: "refs/tags/v1.4.0", COMMIT }, { ecrire });

    // Assert
    assert.equal(code, 0);
    assert.deepEqual(lignes, ["version=1.4.0", "dev=true", "preprod=false", "prod=false", "reportes=preprod,prod"]);
  });

  it("lit « depuis », « jusqu'à » et l'activation d'Azure", async () => {
    // Arrange
    const { lignes, ecrire } = sortie();

    // Act
    await principal("parametres", { EVENEMENT: "manuel", REFERENCE: "refs/heads/main", COMMIT, DEPUIS: "preprod", JUSQUA: "preprod",
      AZURE_ACTIF: "true" }, { ecrire });

    // Assert
    assert.deepEqual(lignes.slice(1), ["dev=false", "preprod=true", "prod=false", "reportes="]);
  });

  it("annonce un refus en annotation d'erreur et rend 1", async () => {
    // Arrange
    const { lignes, ecrire } = sortie();

    // Act
    const code = await principal("parametres", { EVENEMENT: "poussee", REFERENCE: "refs/heads/feature", COMMIT }, { ecrire });

    // Assert
    assert.equal(code, 1);
    assert.match(lignes[0], /^::error::Référence non livrable/u);
  });

  it("exige chaque variable", async () => {
    // Arrange
    const { lignes, ecrire } = sortie();

    // Act
    const code = await principal("parametres", { EVENEMENT: "poussee", REFERENCE: "" }, { ecrire });

    // Assert
    assert.equal(code, 1);
    assert.deepEqual(lignes, ["::error::Variable attendue : REFERENCE"]);
  });
});

describe("principal — manifeste", () => {
  it("écrit le manifeste sur une ligne", async () => {
    // Arrange
    const { lignes, ecrire } = sortie();

    // Act
    const code = await principal("manifeste", { VERSION: "1.0.0", REGISTRE, ...EMPREINTES }, { ecrire });

    // Assert
    assert.equal(code, 0);
    assert.equal(lignes[0], manifesteJson());
  });
});

describe("principal — deployer-ovh", () => {
  const lire = async (chemin) => `contenu de ${chemin}`;

  it("déploie avec l'exécuteur de la connexion fournie et liste les étapes franchies", async () => {
    // Arrange
    const { lignes, ecrire } = sortie();
    const connexions = [];
    const executeur = (connexion) => { connexions.push(connexion); return async () => ({ code: 0, sortie: "" }); };

    // Act
    const code = await principal("deployer-ovh", { MANIFESTE: manifesteJson(), REGISTRE, ...OVH }, { ecrire, executeur, lire });

    // Assert
    assert.equal(code, 0);
    assert.deepEqual(connexions, [{ hote: "pci.vinaitsolution.com", utilisateur: "deploy", cle: "/tmp/cle", hotesConnus: "/tmp/hotes" }]);
    assert.equal(lignes.at(-1), "Version 1.0.0 déployée dans pci-dev");
    assert.equal(lignes[0], "✔ palier préparé");
  });

  it("en cas d'échec, montre la sortie de l'étape fautive et rend 1", async () => {
    // Arrange
    const { lignes, ecrire } = sortie();
    const executeur = () => async ({ commande }) => (commande.startsWith("test -f") ? { code: 3, sortie: "Palier non préparé" } : { code: 0, sortie: "" });

    // Act
    const code = await principal("deployer-ovh", { MANIFESTE: manifesteJson(), REGISTRE, ...OVH }, { ecrire, executeur, lire });

    // Assert
    assert.equal(code, 1);
    assert.deepEqual(lignes, ["✘ palier préparé\nPalier non préparé", "::error::Étape « palier préparé » en échec (code 3)"]);
  });

  it("laisse passer une erreur imprévue de l'exécuteur", async () => {
    // Arrange
    const { ecrire } = sortie();
    const executeur = () => async () => { throw new TypeError("panne"); };

    // Act & Assert
    await assert.rejects(principal("deployer-ovh", { MANIFESTE: manifesteJson(), REGISTRE, ...OVH }, { ecrire, executeur, lire }), TypeError);
  });

  it("transmet le jeton éphémère du registre à l'étape de tirage", async () => {
    // Arrange
    const { ecrire } = sortie();
    const etapes = [];
    const executeur = () => async (etape) => { etapes.push(etape); return { code: 0, sortie: "" }; };
    const env = { MANIFESTE: manifesteJson(), REGISTRE, ...OVH, REGISTRE_UTILISATEUR: "pci-livraison", REGISTRE_JETON: "jeton" };

    // Act
    await principal("deployer-ovh", env, { ecrire, executeur, lire });

    // Assert
    const tirage = etapes.find((etape) => etape.nom === "tirage des images");
    assert.equal(tirage.entree, "jeton");
    assert.match(tirage.commande, /docker login ghcr\.io -u pci-livraison/u);
  });

  it("lit la composition OVH du dépôt par défaut", async () => {
    // Arrange
    const { ecrire } = sortie();
    const entrees = [];
    const executeur = () => async ({ entree }) => { entrees.push(entree ?? ""); return { code: 0, sortie: "" }; };

    // Act
    await principal("deployer-ovh", { MANIFESTE: manifesteJson(), REGISTRE, ...OVH }, { ecrire, executeur });

    // Assert
    assert.ok(entrees.some((entree) => /^name: /mu.test(entree)));
  });
});

describe("principal — commande", () => {
  it("refuse une commande inconnue et rend 2", async () => {
    // Arrange
    const { lignes, ecrire } = sortie();

    // Act
    const code = await principal("detruire", {}, { ecrire });

    // Assert
    assert.equal(code, 2);
    assert.match(lignes[0], /^::error::Commande inconnue : detruire/u);
  });

  it("refuse l'absence de commande", async () => {
    // Arrange
    const { lignes, ecrire } = sortie();

    // Act
    await principal(undefined, {}, { ecrire });

    // Assert
    assert.match(lignes[0], /Commande inconnue : \(aucune\)/u);
  });

  it("se lance en ligne de commande et rend son code de sortie", async () => {
    // Arrange
    const script = fileURLToPath(new URL("./livraison.mjs", import.meta.url));
    const env = { ...process.env, EVENEMENT: "poussee", REFERENCE: "refs/heads/develop", COMMIT };

    // Act
    const { stdout } = await promisify(execFile)(process.execPath, [script, "parametres"], { env });

    // Assert
    assert.match(stdout, /^version=develop-0123456$/mu);
  });
});
