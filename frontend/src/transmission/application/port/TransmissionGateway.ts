import type { Designation, FiltreFile, PageTransmissions, ReferentielDesignation } from "../../domaine/modele/Transmission";

/**
 * Désignation du déclencheur, valeurs désignables et file des transmissions vers les destinations externes (ST-07 a), filtrable sur
 * un statut et une destination ; saisie manuelle d'une déclaration dans SI-SPIN (ST-76).
 */
export interface TransmissionGateway {
  lireReferentiel(): Promise<ReferentielDesignation>;
  lireDesignation(): Promise<Designation>;
  definirDesignation(designation: Designation): Promise<void>;
  listerTransmissions(page: number, filtre?: FiltreFile): Promise<PageTransmissions>;
  saisir(transmission: string): Promise<void>;
}
