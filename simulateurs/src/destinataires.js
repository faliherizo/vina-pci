import { accuse, champ, momentHl7, observation } from "./hl7.js";

export const TYPE_CONTENU = "x-application/hl7-v2+er7";
const MODES = new Set(["accepter", "refuser", "indisponible"]);
const TAILLE_JOURNAL = 1000;

/**
 * Exigences de chaque destinataire simulé : type de message attendu et champs obligatoires. Elles reprennent le message provisoire de la
 * plateforme (ADR 0022 pour SI-SPIN, ADR 0038 pour l'admission) ; le jour où l'INSPQ fixe le format (Q-98), seule cette table change.
 */
export const DESTINATIONS = {
  "si-spin": {
    type: "ORU^R01",
    exigences: [
      ["MSH-10", (message) => champ(message, "MSH", 10)],
      ["PID-3", (message) => champ(message, "PID", 3)],
      ["PID-7", (message) => (/^\d{8}$/.test(champ(message, "PID", 7)) ? "ok" : "")],
      ["PID-8", (message) => champ(message, "PID", 8)],
      ["OBR-2", (message) => champ(message, "OBR", 2)],
      ["OBX PROGRAMME", (message) => observation(message, "PROGRAMME")],
      ["OBX ETAT", (message) => observation(message, "ETAT")],
    ],
  },
  admission: {
    type: "ADT^A08",
    exigences: [
      ["MSH-10", (message) => champ(message, "MSH", 10)],
      ["PID-3", (message) => champ(message, "PID", 3)],
      ["OBX PORTEUR", (message) => observation(message, "PORTEUR")],
    ],
  },
};

/**
 * Destinataires simulés (ST-44) : SI-SPIN (INSPQ) et système d'admission. Ils reçoivent le HL7 v2 en HTTPS comme le feraient les
 * systèmes réels, contrôlent le jeton porteur, le type et les champs obligatoires, et répondent par un accusé MSA synchrone.
 * Le mode de chaque destinataire (accepter, refuser, indisponible) se pilote pour éprouver la reprise et l'exception de la plateforme.
 * Le journal ne garde que des métadonnées (destination, contrôle, type, issue, moment) : jamais un champ du patient.
 */
export class DestinatairesSimules {
  constructor({ jeton = "", horloge = Date.now } = {}) {
    this.jeton = jeton;
    this.horloge = horloge;
    this.reinitialiser();
  }

  reinitialiser() {
    this.modes = new Map(Object.keys(DESTINATIONS).map((destination) => [destination, { mode: "accepter", texte: "" }]));
    this.journal = [];
    this.recus = new Map();
  }

  traiter({ methode, chemin, entetes = {}, corps = "" }) {
    if (methode === "GET" && chemin === "/sante") return { statut: 200, json: { statut: "UP" } };
    if (chemin.startsWith("/_essai/")) return this.essai(methode, chemin, corps);
    const destination = chemin.slice(1);
    if (DESTINATIONS[destination] === undefined) return { statut: 404, json: {} };
    if (methode !== "POST") return { statut: 405, json: {} };
    return this.recevoir(destination, entetes, corps);
  }

  recevoir(destination, entetes, corps) {
    if (this.jeton !== "" && entetes.authorization !== `Bearer ${this.jeton}`) return { statut: 401, json: {} };
    if (!String(entetes["content-type"] ?? "").startsWith(TYPE_CONTENU)) return { statut: 415, json: {} };
    const { mode, texte } = this.modes.get(destination);
    if (mode === "indisponible") return { statut: 503, json: {} };
    const cle = entetes["idempotency-key"];
    const deja = cle === undefined ? undefined : this.recus.get(`${destination}/${cle}`);
    if (deja !== undefined) return { statut: 200, hl7: deja };
    const { code, motif } = this.verdict(destination, corps, mode, texte);
    const reponse = accuse(corps, code, momentHl7(this.horloge()), motif);
    if (cle !== undefined) this.recus.set(`${destination}/${cle}`, reponse);
    this.consigner({ destination, controle: champ(corps, "MSH", 10), type: champ(corps, "MSH", 9), issue: code, motif });
    return { statut: 200, hl7: reponse };
  }

  /** AR si le message est mal formé (type ou champ obligatoire), AE en mode « refuser », AA sinon. */
  verdict(destination, message, mode, texte) {
    const { type, exigences } = DESTINATIONS[destination];
    if (champ(message, "MSH", 9) !== type) return { code: "AR", motif: `Type attendu : ${type}` };
    const manquant = exigences.find(([, lire]) => lire(message) === "");
    if (manquant !== undefined) return { code: "AR", motif: `Champ obligatoire absent : ${manquant[0]}` };
    if (mode === "refuser") return { code: "AE", motif: texte || "Refus simulé" };
    return { code: "AA", motif: "" };
  }

  consigner(entree) {
    this.journal.push({ ...entree, recuLe: new Date(this.horloge()).toISOString() });
    if (this.journal.length > TAILLE_JOURNAL) this.journal.shift();
  }

  essai(methode, chemin, corps) {
    if (methode === "GET" && chemin === "/_essai/journal") return { statut: 200, json: { elements: [...this.journal] } };
    if (methode === "POST" && chemin === "/_essai/reinitialiser") {
      this.reinitialiser();
      return { statut: 204 };
    }
    if (methode === "POST" && chemin === "/_essai/mode") return this.changerMode(corps);
    return { statut: 404, json: {} };
  }

  changerMode(corps) {
    let demande;
    try {
      demande = JSON.parse(corps);
    } catch {
      return { statut: 400, json: { erreur: "JSON illisible" } };
    }
    if (DESTINATIONS[demande.destination] === undefined || !MODES.has(demande.mode)) {
      return { statut: 400, json: { erreur: "destination ou mode inconnu" } };
    }
    this.modes.set(demande.destination, { mode: demande.mode, texte: String(demande.texte ?? "").slice(0, 200) });
    return { statut: 200, json: { destination: demande.destination, mode: demande.mode } };
  }
}
