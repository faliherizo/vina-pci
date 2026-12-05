import { createConnection } from "node:net";
import { decadrer, encadrer } from "./hl7.js";

/** Envoie un message en trame MLLP et rend l'accusé reçu ; délai dépassé ou connexion fermée sans accusé : erreur. */
export function envoyerMllp({ hote, port, message, delai = 10_000 }) {
  return new Promise((resoudre, rejeter) => {
    let tampon = "";
    const connexion = createConnection({ host: hote, port }, () => connexion.write(encadrer(message)));
    connexion.setTimeout(delai, () => connexion.destroy(new Error(`Aucun accusé en ${delai} ms`)));
    connexion.on("data", (morceau) => {
      tampon += morceau.toString("utf8");
      const reponse = decadrer(tampon);
      if (reponse !== undefined) {
        connexion.end();
        resoudre(reponse);
      }
    });
    connexion.on("error", rejeter);
    connexion.on("close", () => rejeter(new Error("Connexion fermée sans accusé")));
  });
}
