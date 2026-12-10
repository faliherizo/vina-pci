import type { Capture } from "../../domaine/modele/Billet";

/**
 * Capture de l'écran courant, prise avant l'ouverture de la modale de signalement (ADR 0060) : les champs de saisie et les modales
 * en sont exclus. Rejette si le navigateur ne peut pas la produire ; le signalement part alors sans capture.
 */
export interface CaptureEcran {
  capturer(): Promise<Capture>;
}
