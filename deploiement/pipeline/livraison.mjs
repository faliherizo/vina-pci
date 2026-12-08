#!/usr/bin/env node
/**
 * Ligne de commande de la chaîne de livraison (ADR 0057), appelée par les étapes GitHub Actions :
 *   parametres    plan de livraison (sorties `clé=valeur` pour $GITHUB_OUTPUT) ;
 *   manifeste     manifeste des images par empreinte (JSON sur une ligne) ;
 *   deployer-ovh  déploiement d'un palier sur le serveur OVH, retour arrière compris.
 * Les entrées viennent de l'environnement (jamais d'arguments interpolés par l'orchestrateur), les secrets aussi.
 */
import { readFile } from "node:fs/promises";
import { fileURLToPath } from "node:url";
import { dirname, join } from "node:path";
import { LivraisonRefusee, planDeLivraison } from "./paliers.mjs";
import { creerManifeste, lireManifeste } from "./manifeste.mjs";
import { DeploiementEchoue, FICHIERS, deployer, palierOvh } from "./ovh.mjs";
import { executeurSsh } from "./executeur.mjs";

const COMPOSITION_OVH = join(dirname(fileURLToPath(import.meta.url)), "..", "ovh");

function exiger(env, nom) {
  const valeur = env[nom];
  if (valeur === undefined || valeur === "") throw new LivraisonRefusee(`Variable attendue : ${nom}`);
  return valeur;
}

function parametres(env, ecrire) {
  const plan = planDeLivraison({
    evenement: exiger(env, "EVENEMENT"),
    reference: exiger(env, "REFERENCE"),
    commit: exiger(env, "COMMIT"),
    depuis: env.DEPUIS || "dev",
    jusqua: env.JUSQUA || "dev",
    azureActif: env.AZURE_ACTIF === "true",
  });
  ecrire(`version=${plan.version}`);
  for (const [palier, actif] of Object.entries(plan.paliers)) ecrire(`${palier}=${actif}`);
  ecrire(`reportes=${plan.reportes.join(",")}`);
}

function manifeste(env, ecrire) {
  ecrire(JSON.stringify(creerManifeste({
    version: exiger(env, "VERSION"),
    registre: exiger(env, "REGISTRE"),
    empreintes: { api: exiger(env, "EMPREINTE_API"), web: exiger(env, "EMPREINTE_WEB"), oidc: exiger(env, "EMPREINTE_OIDC") },
  })));
}

async function deployerOvh(env, ecrire, dependances) {
  const recu = lireManifeste(exiger(env, "MANIFESTE"), exiger(env, "REGISTRE"));
  const palier = palierOvh({ repertoire: exiger(env, "PCI_OVH_REPERTOIRE"), projet: exiger(env, "PCI_OVH_PROJET") });
  const executer = dependances.executeur({
    hote: exiger(env, "PCI_OVH_HOTE"),
    utilisateur: exiger(env, "PCI_OVH_UTILISATEUR"),
    cle: exiger(env, "PCI_OVH_CLE"),
    hotesConnus: exiger(env, "PCI_OVH_HOTES_CONNUS"),
  });
  const contenus = Object.fromEntries(await Promise.all(FICHIERS.map(async (chemin) => [chemin, await dependances.lire(chemin)])));
  // Jeton éphémère du job (lecture des paquets) : sans lui, le serveur tire avec sa propre configuration (images publiques).
  const acces = env.REGISTRE_JETON ? { serveur: exiger(env, "REGISTRE").split("/")[0], utilisateur: exiger(env, "REGISTRE_UTILISATEUR"),
    jeton: env.REGISTRE_JETON } : undefined;
  try {
    for (const ligne of await deployer(executer, palier, recu, { contenus, acces })) ecrire(`✔ ${ligne.etape}`);
    ecrire(`Version ${recu.version} déployée dans ${palier.projet}`);
  } catch (erreur) {
    if (!(erreur instanceof DeploiementEchoue)) throw erreur;
    for (const ligne of erreur.journal) ecrire(`${ligne.code === 0 ? "✔" : "✘"} ${ligne.etape}${ligne.code === 0 ? "" : `\n${ligne.sortie}`}`);
    throw erreur;
  }
}

const COMMANDES = { parametres, manifeste, "deployer-ovh": deployerOvh };

/** Point d'entrée testable : rend le code de sortie ; un refus s'annonce en annotation d'erreur GitHub. */
export async function principal(commande, env, { ecrire, executeur = executeurSsh, lire = (chemin) => readFile(join(COMPOSITION_OVH, chemin), "utf8") }) {
  const action = COMMANDES[commande];
  if (action === undefined) {
    ecrire(`::error::Commande inconnue : ${commande ?? "(aucune)"} (${Object.keys(COMMANDES).join(", ")})`);
    return 2;
  }
  try {
    await action(env, ecrire, { executeur, lire });
    return 0;
  } catch (erreur) {
    if (!(erreur instanceof LivraisonRefusee || erreur instanceof DeploiementEchoue)) throw erreur;
    ecrire(`::error::${erreur.message}`);
    return 1;
  }
}

// Lancement en ligne de commande : exercé en sous-processus par livraison.test.mjs, que la couverture de node:test ne suit pas.
/* node:coverage ignore next 3 */
if (process.argv[1] === fileURLToPath(import.meta.url)) {
  process.exitCode = await principal(process.argv[2], process.env, { ecrire: (ligne) => console.log(ligne) });
}
