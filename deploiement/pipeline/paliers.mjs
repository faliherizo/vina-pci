/**
 * Plan de livraison (ADR 0057) : quels paliers une référence atteint, et sur quelle cible. Règles seules, sans E/S : l'orchestrateur
 * GitHub et, plus tard, celui d'Azure DevOps lisent les mêmes.
 */

export const PALIERS = Object.freeze(["dev", "preprod", "prod"]);

/** Cible de chaque palier : dev sur le serveur OVH de démonstration ; preprod et prod sur Azure, une fois l'abonnement ouvert. */
export const CIBLES = Object.freeze({ dev: "ovh", preprod: "azure", prod: "azure" });

const ETIQUETTE = /^refs\/tags\/v(\d+\.\d+\.\d+)$/u;
const BRANCHE = /^refs\/heads\/(.+)$/u;
const COMMIT = /^[0-9a-f]{40}$/u;

/** Refus d'une demande de livraison : le premier job échoue avec ce message, avant toute construction ou approbation. */
export class LivraisonRefusee extends Error {
  constructor(message) {
    super(message);
    this.name = "LivraisonRefusee";
  }
}

/** Dernier palier qu'une référence peut atteindre : develop → dev, main → preprod, étiquette vX.Y.Z → prod ; aucune autre. */
export function palierMaximal(reference) {
  if (ETIQUETTE.test(reference)) return "prod";
  if (reference === "refs/heads/main") return "preprod";
  if (reference === "refs/heads/develop") return "dev";
  throw new LivraisonRefusee(`Référence non livrable : ${reference} (develop, main ou étiquette vX.Y.Z)`);
}

/** Version livrée : celle de l'étiquette, sinon la branche suivie des sept premiers caractères du commit. */
export function version(reference, commit) {
  if (!COMMIT.test(commit)) throw new LivraisonRefusee(`Commit invalide : ${commit}`);
  const etiquette = ETIQUETTE.exec(reference);
  if (etiquette !== null) return etiquette[1];
  const branche = BRANCHE.exec(reference);
  if (branche === null) throw new LivraisonRefusee(`Référence non livrable : ${reference}`);
  return `${branche[1].replaceAll(/[^A-Za-z0-9.-]/gu, "-")}-${commit.slice(0, 7)}`;
}

function rang(palier) {
  const position = PALIERS.indexOf(palier);
  if (position < 0) throw new LivraisonRefusee(`Palier inconnu : ${palier}`);
  return position;
}

/** Paliers demandés : une poussée va de dev au maximum de sa référence ; une demande manuelle, de « depuis » à « jusqu'à ». */
function paliersDemandes({ evenement, reference, depuis, jusqua }) {
  const maximal = palierMaximal(reference);
  if (evenement !== "manuel") return PALIERS.slice(0, rang(maximal) + 1);
  if (rang(depuis) > rang(jusqua)) throw new LivraisonRefusee(`« depuis » (${depuis}) est au-delà de « jusqu'à » (${jusqua})`);
  if (rang(jusqua) > rang(maximal)) throw new LivraisonRefusee(`${reference} ne peut pas aller jusqu'à ${jusqua} (au plus ${maximal})`);
  return PALIERS.slice(rang(depuis), rang(jusqua) + 1);
}

/**
 * Plan complet : version, paliers à déployer et paliers reportés (cible Azure inactive). Un palier reporté n'est pas un échec : la
 * livraison s'arrête avant lui, et le dit.
 */
export function planDeLivraison({ evenement, reference, commit, depuis = "dev", jusqua = "dev", azureActif = false }) {
  const demandes = paliersDemandes({ evenement, reference, depuis, jusqua });
  const actifs = demandes.filter((palier) => CIBLES[palier] !== "azure" || azureActif);
  const reportes = demandes.filter((palier) => !actifs.includes(palier));
  return Object.freeze({
    version: version(reference, commit),
    paliers: Object.freeze(Object.fromEntries(PALIERS.map((palier) => [palier, actifs.includes(palier)]))),
    reportes: Object.freeze(reportes),
  });
}
