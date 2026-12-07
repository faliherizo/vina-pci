import { momentHl7, SEGMENT } from "./hl7.js";

const CHIFFRES = 6;
const JOUR = 24 * 3600 * 1000;

/** Message HL7 d'un gabarit : chaque {champ} est remplacé ; un champ non fourni est une erreur, jamais une chaîne vide silencieuse. */
export function rendre(gabarit, valeurs) {
  return gabarit.join(SEGMENT).replace(/\{(\w+)\}/g, (_tout, nom) => {
    if (valeurs[nom] === undefined) throw new Error(`Champ HL7 {${nom}} non fourni`);
    return valeurs[nom];
  }) + SEGMENT;
}

/**
 * Valeurs fictives d'un patient et d'un séjour : nom « Fictif », NAM et dossier au hasard (aléatoire injecté pour des essais
 * reproductibles). Les paramètres (établissement, unités, organisme, acte, chirurgien, clinique) viennent de la ligne de commande.
 * Le rendez-vous eRDV (ST-51) tombe une semaine après l'horloge, puis est déplacé au lendemain de cette date.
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
    clinique: parametres.clinique ?? "CLIN-SIM",
    dossier: `SIM-${suffixe}`,
    nam: `FICT${suffixe}${nombre().slice(0, 2)}`,
    nom: "Fictif",
    prenom: `Simule${suffixe}`,
    naissance: "19800101",
    sexe: "F",
    visite: `VSIM-${suffixe}`,
    prelevement: `PSIM-${suffixe}`,
    rendezVous: `RDV-SIM-${suffixe}`,
    debutRendezVous: momentHl7(horloge() + 7 * JOUR).slice(0, 12),
    debutDeplace: momentHl7(horloge() + 8 * JOUR).slice(0, 12),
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
