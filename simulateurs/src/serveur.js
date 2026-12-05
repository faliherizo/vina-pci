import { DestinatairesSimules } from "./destinataires.js";
import { creerServeur } from "./http.js";

/** Point d'entrée du conteneur (exclu de la couverture : aucune décision, seulement la lecture de l'environnement). */
if (process.env.NODE_ENV === "production") throw new Error("Simulateurs d'essai : jamais en production.");
const PORT = Number(process.env.SIMULATEURS_PORT ?? "8080");
creerServeur(new DestinatairesSimules({ jeton: process.env.SIMULATEURS_JETON ?? "" })).listen(PORT, () => {
  process.stdout.write(`Simulateurs PCI à l'écoute sur le port ${PORT} : /si-spin, /admission, /_essai/journal\n`);
});
