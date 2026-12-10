import { ErreurApi, type ErreurDeChamp } from "../../../commun/domaine/erreur/ErreursApi";
import type { NouveauBillet } from "../modele/Billet";

/** Bornes du serveur (ST-68, CA-1), vérifiées ici pour signaler tout en une fois sans aller-retour. */
export const TITRE_MAX = 120;
export const DESCRIPTION_MAX = 4000;
export const ECRAN_MAX = 300;
export const MESSAGE_MAX = 4000;
/** 3 Mio : au-delà, le serveur refuse la capture. */
export const CAPTURE_MAX_OCTETS = 3 * 1024 * 1024;

/** Taille décodée d'un contenu base64 (sans préfixe `data:`), remplissage « = » déduit. */
export function octetsDuBase64(base64: string): number {
  const remplissage = base64.endsWith("==") ? 2 : base64.endsWith("=") ? 1 : 0;
  return Math.floor((base64.length * 3) / 4) - remplissage;
}

/** Champ texte requis et borné : code « requis » s'il est vide, « trop long » au-delà du maximum, comme le serveur. */
function erreurDuTexte(champ: string, texte: string, maximum: number, codes: readonly [string, string]): readonly ErreurDeChamp[] {
  if (texte.trim().length === 0) return [{ champ, code: codes[0] }];
  return texte.length > maximum ? [{ champ, code: codes[1] }] : [];
}

function erreursDuTexte(saisie: NouveauBillet): readonly ErreurDeChamp[] {
  return [
    ...erreurDuTexte("titre", saisie.titre, TITRE_MAX, ["soutien.titre-requis", "soutien.titre-trop-long"]),
    ...(saisie.priorite === null ? [{ champ: "priorite", code: "soutien.priorite-invalide" }] : []),
    ...erreurDuTexte("description", saisie.description, DESCRIPTION_MAX, ["soutien.description-requise", "soutien.description-trop-longue"]),
    ...(saisie.ecran.length <= ECRAN_MAX ? [] : [{ champ: "ecran", code: "soutien.ecran-invalide" }]),
  ];
}

function erreursDuConsentement(saisie: NouveauBillet): readonly ErreurDeChamp[] {
  const capture = saisie.capture;
  return [
    ...(capture !== null && octetsDuBase64(capture.base64) > CAPTURE_MAX_OCTETS
      ? [{ champ: "capture", code: "soutien.capture-trop-grande" }] : []),
    ...(saisie.consentementEnvoi ? [] : [{ champ: "consentementEnvoi", code: "soutien.consentement-requis" }]),
    ...(capture !== null && !saisie.attestationCapture ? [{ champ: "attestationCapture", code: "soutien.attestation-capture-requise" }] : []),
  ];
}

/** Miroir de la validation du serveur : toutes les erreurs en une fois (400), ou `null` si la saisie est recevable. */
export function validerSaisie(saisie: NouveauBillet): ErreurApi | null {
  const erreurs = [...erreursDuTexte(saisie), ...erreursDuConsentement(saisie)];
  return erreurs.length === 0 ? null : new ErreurApi(400, "commun.validation.invalide", erreurs);
}

/** Réponse du fil : 1 à 4 000 caractères. */
export function validerMessage(texte: string): ErreurApi | null {
  const erreurs = erreurDuTexte("texte", texte, MESSAGE_MAX, ["soutien.texte-requis", "soutien.texte-trop-long"]);
  return erreurs.length === 0 ? null : new ErreurApi(400, "commun.validation.invalide", erreurs);
}
