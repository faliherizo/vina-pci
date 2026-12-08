/**
 * Manifeste de livraison (ADR 0057) : la version et chaque image par empreinte, seul objet promu d'un palier à l'autre. Une image
 * citée par étiquette pourrait changer entre deux paliers ; une empreinte, jamais.
 */
import { LivraisonRefusee } from "./paliers.mjs";

/** Images de la plateforme et variable qui les désigne dans la composition du palier. */
export const IMAGES = Object.freeze({ api: "PCI_IMAGE_API", web: "PCI_IMAGE_WEB", oidc: "PCI_IMAGE_OIDC" });

const REGISTRE = /^[a-z0-9.-]+(?::\d+)?(?:\/[a-z0-9._-]+)+$/u;
const EMPREINTE = /^sha256:[0-9a-f]{64}$/u;
const VERSION = /^[A-Za-z0-9.-]{1,80}$/u;

/** Référence complète d'une image : `<registre>/pci-<nom>@sha256:<64 hexadécimaux>`. */
export function referenceImage(registre, nom, empreinte) {
  if (!REGISTRE.test(registre)) throw new LivraisonRefusee(`Registre invalide : ${registre}`);
  if (!EMPREINTE.test(empreinte)) throw new LivraisonRefusee(`Empreinte invalide pour ${nom} : ${empreinte}`);
  return `${registre}/pci-${nom}@${empreinte}`;
}

/** Manifeste produit par l'étape « images ». */
export function creerManifeste({ version, registre, empreintes }) {
  if (!VERSION.test(version)) throw new LivraisonRefusee(`Version invalide : ${version}`);
  const images = Object.fromEntries(Object.keys(IMAGES).map((nom) => [nom, referenceImage(registre, nom, empreintes[nom])]));
  return Object.freeze({ version, images: Object.freeze(images) });
}

function referenceValide(nom, reference, registre) {
  const [depot, empreinte] = typeof reference === "string" ? reference.split("@") : [];
  if (depot !== `${registre}/pci-${nom}`) throw new LivraisonRefusee(`Image ${nom} hors du registre attendu : ${reference}`);
  return referenceImage(registre, nom, empreinte ?? "");
}

/** Relit un manifeste reçu (JSON) : version admise, les trois images présentes, du registre attendu et par empreinte. */
export function lireManifeste(texte, registre) {
  let brut;
  try {
    brut = JSON.parse(texte);
  } catch {
    throw new LivraisonRefusee("Manifeste illisible (JSON attendu)");
  }
  if (typeof brut?.version !== "string" || !VERSION.test(brut.version)) throw new LivraisonRefusee("Manifeste sans version valide");
  const images = Object.fromEntries(Object.keys(IMAGES).map((nom) => [nom, referenceValide(nom, brut.images?.[nom], registre)]));
  return Object.freeze({ version: brut.version, images: Object.freeze(images) });
}

/** Contenu du fichier `.env.images` du palier : une variable par image, lue par la composition. */
export function variablesImages(manifeste) {
  const lignes = Object.entries(IMAGES).map(([nom, variable]) => `${variable}=${manifeste.images[nom]}`);
  return [`PCI_VERSION=${manifeste.version}`, ...lignes].join("\n") + "\n";
}
