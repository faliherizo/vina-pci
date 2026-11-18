import type { Designation, PageTransmissions, ReferentielDesignation } from "../../domaine/modele/Transmission";

/** Désignation du déclencheur, valeurs désignables et file des transmissions vers les destinations externes (ST-07 a). */
export interface TransmissionGateway {
  lireReferentiel(): Promise<ReferentielDesignation>;
  lireDesignation(): Promise<Designation>;
  definirDesignation(designation: Designation): Promise<void>;
  listerTransmissions(page: number): Promise<PageTransmissions>;
}
