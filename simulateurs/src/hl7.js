/** Lecture et écriture HL7 v2 (ER7) minimales, sans dépendance : segments séparés par CR, champs par « | », composantes par « ^ ». */

export const SEGMENT = "\r";
const DEBUT_TRAME = "\x0b";
const FIN_TRAME = "\x1c\r";

/** Segments d'un message, dans l'ordre ; un message vide n'en a aucun. */
export function segments(message) {
  return String(message).split(/\r\n|\r|\n/).filter((ligne) => ligne.length > 0).map((ligne) => ligne.split("|"));
}

/** Champ n du premier segment `nom` (numérotation HL7 : MSH-1 est le séparateur « | », donc MSH-n est l'indice n - 1). */
export function champ(message, nom, rang) {
  const segment = segments(message).find((champs) => champs[0] === nom);
  if (segment === undefined) return "";
  const indice = nom === "MSH" ? rang - 1 : rang;
  return segment[indice] ?? "";
}

/** Valeur d'un OBX par son identifiant (OBX-3), ou chaîne vide. */
export function observation(message, identifiant) {
  const obx = segments(message).find((champs) => champs[0] === "OBX" && champs[3]?.split("^")[0] === identifiant);
  return obx?.[5] ?? "";
}

/** Accusé ACK : MSH en miroir de l'émetteur, MSA avec le code et le numéro de contrôle reçu, texte facultatif (MSA-3). */
export function accuse(message, code, moment, texte = "") {
  const emetteur = [champ(message, "MSH", 3), champ(message, "MSH", 4)];
  const destinataire = [champ(message, "MSH", 5), champ(message, "MSH", 6)];
  const controle = champ(message, "MSH", 10);
  const msh = ["MSH", "^~\\&", ...destinataire, ...emetteur, moment, "", "ACK", `ACK-${controle}`, "P", champ(message, "MSH", 12) || "2.5"];
  const msa = ["MSA", code, controle, ...(texte === "" ? [] : [texte])];
  return [msh.join("|"), msa.join("|")].join(SEGMENT) + SEGMENT;
}

/** Trame MLLP : VT, message, FS CR. */
export function encadrer(message) {
  return DEBUT_TRAME + message + FIN_TRAME;
}

/** Message d'une trame MLLP complète, ou undefined si la trame est incomplète. */
export function decadrer(tampon) {
  const debut = tampon.indexOf(DEBUT_TRAME);
  const fin = tampon.indexOf(FIN_TRAME, debut + 1);
  if (debut < 0 || fin < 0) return undefined;
  return tampon.slice(debut + 1, fin);
}

/** Moment HL7 (AAAAMMJJHHMMSS, UTC) d'un instant en millisecondes. */
export function momentHl7(instant) {
  return new Date(instant).toISOString().replace(/[-:T]/g, "").slice(0, 14);
}
