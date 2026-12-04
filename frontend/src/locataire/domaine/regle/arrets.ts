import type { ArretEnVigueur, AvisArret, StatutAvisArret } from "../modele/ArretPlanifie";

/** État d'un avis à cet instant : retiré, terminé (fin atteinte), en cours (début atteint) ou à venir. */
export function statutAvisArret(avis: AvisArret, maintenant: Date): StatutAvisArret {
  if (avis.retireLe !== null) return "RETIRE";
  const instant = maintenant.getTime();
  if (instant >= Date.parse(avis.fin)) return "TERMINE";
  return instant >= Date.parse(avis.debut) ? "EN_COURS" : "A_VENIR";
}

/** Message du bandeau dans la langue de l'interface : français pour fr-*, anglais sinon (les deux langues du produit). */
export function messageDansLaLangue(arret: Pick<ArretEnVigueur, "messageFr" | "messageEn">, langue: string): string {
  return langue.startsWith("fr") ? arret.messageFr : arret.messageEn;
}

/**
 * Instant ISO 8601 d'une date et heure saisies dans un champ `datetime-local` (heure locale du navigateur) ; `null` si la saisie
 * est vide ou invalide, ce que le serveur refuse sur le champ.
 */
export function instantSaisi(valeur: string): string | null {
  if (valeur.trim() === "") return null;
  const temps = new Date(valeur).getTime();
  return Number.isNaN(temps) ? null : new Date(temps).toISOString();
}
