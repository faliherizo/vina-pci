/**
 * Exécution distante par SSH (ADR 0057). L'hôte n'est admis que si son empreinte figure au fichier `known_hosts` fourni
 * (`StrictHostKeyChecking=yes`) : un serveur substitué refuse la connexion au lieu de recevoir la clé de déploiement.
 */
import { spawn } from "node:child_process";
import { LivraisonRefusee } from "./paliers.mjs";

const HOTE = /^[A-Za-z0-9.-]+$/u;
const UTILISATEUR = /^[a-z_][a-z0-9_-]{0,31}$/u;

/** Arguments de `ssh` pour une commande distante, sans mot de passe ni question interactive. */
export function argumentsSsh({ hote, utilisateur, cle, hotesConnus }, commande) {
  if (!HOTE.test(hote)) throw new LivraisonRefusee(`Hôte invalide : ${hote}`);
  if (!UTILISATEUR.test(utilisateur)) throw new LivraisonRefusee(`Utilisateur invalide : ${utilisateur}`);
  return [
    "-i", cle,
    "-o", "BatchMode=yes",
    "-o", "IdentitiesOnly=yes",
    "-o", "StrictHostKeyChecking=yes",
    "-o", `UserKnownHostsFile=${hotesConnus}`,
    "-o", "ConnectTimeout=20",
    // Une connexion morte (serveur figé, réseau coupé) se rompt en une minute au lieu d'attendre le délai du job.
    "-o", "ServerAliveInterval=15",
    "-o", "ServerAliveCountMax=4",
    `${utilisateur}@${hote}`,
    commande,
  ];
}

/**
 * Exécuteur générique : lance `programme` avec les arguments formés pour chaque commande, transmet l'entrée éventuelle et rend le
 * code de sortie et la sortie combinée. Un programme introuvable rend le code 127, comme un interpréteur.
 */
export function creerExecuteur(programme, argumentsDe) {
  return ({ commande, entree }) => new Promise((resoudre) => {
    const processus = spawn(programme, argumentsDe(commande), { stdio: ["pipe", "pipe", "pipe"] });
    const morceaux = [];
    processus.stdout.on("data", (morceau) => morceaux.push(morceau));
    processus.stderr.on("data", (morceau) => morceaux.push(morceau));
    processus.on("error", (erreur) => resoudre({ code: 127, sortie: erreur.message }));
    processus.on("close", (code) => resoudre({ code: code ?? 1, sortie: Buffer.concat(morceaux).toString("utf8") }));
    // Une commande qui se termine sans lire son entrée ferme le tube (EPIPE) : seul son code de sortie fait foi.
    processus.stdin.on("error", () => {});
    processus.stdin.end(entree ?? "");
  });
}

/** Exécuteur SSH du palier ; `programme` ne change que pour les essais. */
export function executeurSsh(connexion, programme = "ssh") {
  argumentsSsh(connexion, "");
  return creerExecuteur(programme, (commande) => argumentsSsh(connexion, commande));
}
