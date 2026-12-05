import { momentHl7, SEGMENT } from "./hl7.js";

const CHIFFRES = 6;

/** Message HL7 d'un gabarit : chaque {champ} est remplacé ; un champ non fourni est une erreur, jamais une chaîne vide silencieuse. */
export function rendre(gabarit, valeurs) {
  return gabarit.join(SEGMENT).replace(/\{(\w+)\}/g, (_tout, nom) => {
    if (valeurs[nom] === undefined) throw new Error(`Champ HL7 {${nom}} non fourni`);
    return valeurs[nom];
  }) + SEGMENT;
}

/**
 * Valeurs fictives d'un patient et d'un séjour : nom « Fictif », NAM et dossier au hasard (aléatoire injecté pour des essais
 * reproductibles). Les paramètres (établissement, unités, organisme, acte, chirurgien) viennent de la ligne de commande.
 */
export function valeursFictives({ aleatoire = Math.random, horloge = Date.now, parametres = {} } = {}) {
  const nombre = () => String(Math.floor(aleatoire() * 10 ** CHIFFRES)).padStart(CHIFFRES, "0");
  const suffixe = nombre();
  return {
    etablissement: parametres.etablissement ?? "E2E-MLLP",
    unite: parametres.unite ?? "URG",
    uniteDestination: parametres.uniteDestination ?? parametres.unite ?? "URG",
    organisme: parametres.organisme ?? "SARM",
    acte: parametres.acte ?? "1VG87LA",
    chirurgien: parametres.chirurgien ?? "CHIR-SIM",
    dossier: `SIM-${suffixe}`,
    nam: `FICT${suffixe}${nombre().slice(0, 2)}`,
    nom: "Fictif",
    prenom: `Simule${suffixe}`,
    naissance: "19800101",
    sexe: "F",
    visite: `VSIM-${suffixe}`,
    prelevement: `PSIM-${suffixe}`,
    moment: momentHl7(horloge()).slice(0, 12),
  };
}

/** Messages d'un scénario, chacun avec son numéro de contrôle propre (MSH-10) ; le patient et le séjour sont communs. */
export function messagesDuScenario(donnees, nom, valeurs) {
  const scenario = donnees.scenarios[nom];
  if (scenario === undefined) throw new Error(`Scénario inconnu : ${nom} (connus : ${Object.keys(donnees.scenarios).join(", ")})`);
  return scenario.messages.map((message, rang) => rendre(donnees.messages[message],
    { ...valeurs, controle: `${valeurs.dossier}-${rang + 1}` }));
}
