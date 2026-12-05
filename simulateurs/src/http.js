import { createServer } from "node:http";
import { TYPE_CONTENU } from "./destinataires.js";

const TAILLE_MAXIMALE = 65_536;

async function lire(requete) {
  let texte = "";
  for await (const morceau of requete) {
    texte += morceau;
    if (texte.length > TAILLE_MAXIMALE) throw new RangeError("corps trop grand");
  }
  return texte;
}

/** Serveur HTTP des destinataires simulés ; aucun corps n'est journalisé (les messages portent des données de patient, même fictives). */
export function creerServeur(destinataires) {
  return createServer(async (requete, reponse) => {
    try {
      const url = new URL(requete.url, "http://simulateurs");
      const rendu = destinataires.traiter({ methode: requete.method, chemin: url.pathname, entetes: requete.headers, corps: await lire(requete) });
      const entetes = { "Cache-Control": "no-store", "X-Content-Type-Options": "nosniff" };
      if (rendu.hl7 !== undefined) entetes["Content-Type"] = TYPE_CONTENU;
      if (rendu.json !== undefined) entetes["Content-Type"] = "application/json; charset=utf-8";
      reponse.writeHead(rendu.statut, entetes).end(rendu.hl7 ?? (rendu.json === undefined ? "" : JSON.stringify(rendu.json)));
    } catch (erreur) {
      reponse.writeHead(erreur instanceof RangeError ? 413 : 400).end();
    }
  });
}
