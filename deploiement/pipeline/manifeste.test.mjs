import { describe, it } from "node:test";
import assert from "node:assert/strict";
import { creerManifeste, lireManifeste, referenceImage, variablesImages } from "./manifeste.mjs";
import { LivraisonRefusee } from "./paliers.mjs";

const REGISTRE = "ghcr.io/faliherizo";
const empreinte = (chiffre) => `sha256:${chiffre.repeat(64)}`;
const EMPREINTES = { api: empreinte("a"), web: empreinte("b"), oidc: empreinte("c") };

describe("creerManifeste", () => {
  it("désigne chaque image par son empreinte dans le registre", () => {
    // Act
    const manifeste = creerManifeste({ version: "develop-0123456", registre: REGISTRE, empreintes: EMPREINTES });

    // Assert
    assert.deepEqual(manifeste, {
      version: "develop-0123456",
      images: {
        api: `${REGISTRE}/pci-api@${empreinte("a")}`,
        web: `${REGISTRE}/pci-web@${empreinte("b")}`,
        oidc: `${REGISTRE}/pci-oidc@${empreinte("c")}`,
      },
    });
  });

  it("refuse une image sans empreinte", () => {
    // Act & Assert
    assert.throws(() => creerManifeste({ version: "1.0.0", registre: REGISTRE, empreintes: { ...EMPREINTES, web: undefined } }),
      /Empreinte invalide pour web/u);
  });

  it("refuse une version hors norme, qui finirait dans une commande distante", () => {
    // Act & Assert
    assert.throws(() => creerManifeste({ version: "1.0; rm -rf /", registre: REGISTRE, empreintes: EMPREINTES }), LivraisonRefusee);
  });
});

describe("referenceImage", () => {
  it("refuse un registre hors norme", () => {
    // Act & Assert
    assert.throws(() => referenceImage("GHCR.io/$(id)", "api", empreinte("a")), /Registre invalide/u);
  });
});

describe("lireManifeste", () => {
  const valide = () => creerManifeste({ version: "1.0.0", registre: REGISTRE, empreintes: EMPREINTES });

  it("relit un manifeste conforme", () => {
    // Arrange
    const texte = JSON.stringify(valide());

    // Act
    const manifeste = lireManifeste(texte, REGISTRE);

    // Assert
    assert.deepEqual(manifeste, valide());
  });

  it("refuse un texte qui n'est pas du JSON", () => {
    // Act & Assert
    assert.throws(() => lireManifeste("{", REGISTRE), /illisible/u);
  });

  it("refuse un manifeste sans version", () => {
    // Act & Assert
    assert.throws(() => lireManifeste(JSON.stringify({ images: valide().images }), REGISTRE), /sans version/u);
  });

  it("refuse une image citée par étiquette plutôt que par empreinte", () => {
    // Arrange
    const texte = JSON.stringify({ ...valide(), images: { ...valide().images, api: `${REGISTRE}/pci-api:latest` } });

    // Act & Assert
    assert.throws(() => lireManifeste(texte, REGISTRE), /hors du registre attendu/u);
  });

  it("refuse une image d'un autre registre", () => {
    // Arrange
    const texte = JSON.stringify({ ...valide(), images: { ...valide().images, oidc: `docker.io/pirate/pci-oidc@${empreinte("c")}` } });

    // Act & Assert
    assert.throws(() => lireManifeste(texte, REGISTRE), /Image oidc hors du registre attendu/u);
  });

  it("refuse une image absente ou d'un autre type", () => {
    // Arrange
    const texte = JSON.stringify({ version: "1.0.0", images: { api: 42 } });

    // Act & Assert
    assert.throws(() => lireManifeste(texte, REGISTRE), /Image api/u);
  });

  it("refuse une empreinte tronquée", () => {
    // Arrange
    const texte = JSON.stringify({ ...valide(), images: { ...valide().images, api: `${REGISTRE}/pci-api@sha256:abc` } });

    // Act & Assert
    assert.throws(() => lireManifeste(texte, REGISTRE), /Empreinte invalide pour api/u);
  });

  it("refuse un manifeste sans images", () => {
    // Act & Assert
    assert.throws(() => lireManifeste(JSON.stringify({ version: "1.0.0" }), REGISTRE), /Image api/u);
  });
});

describe("variablesImages", () => {
  it("écrit la version et une variable par image", () => {
    // Arrange
    const manifeste = creerManifeste({ version: "1.0.0", registre: REGISTRE, empreintes: EMPREINTES });

    // Act
    const contenu = variablesImages(manifeste);

    // Assert
    assert.equal(contenu, [
      "PCI_VERSION=1.0.0",
      `PCI_IMAGE_API=${REGISTRE}/pci-api@${empreinte("a")}`,
      `PCI_IMAGE_WEB=${REGISTRE}/pci-web@${empreinte("b")}`,
      `PCI_IMAGE_OIDC=${REGISTRE}/pci-oidc@${empreinte("c")}`,
      "",
    ].join("\n"));
  });
});
