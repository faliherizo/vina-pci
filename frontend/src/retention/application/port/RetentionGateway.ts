import type { DureesRetention, PagePurges } from "../../domaine/modele/Retention";

/** Durées de conservation du tenant et registre des purges (MT-08 b). */
export interface RetentionGateway {
  lireDurees(): Promise<DureesRetention>;
  definirDurees(durees: Readonly<Record<string, number>>): Promise<void>;
  listerPurges(page: number): Promise<PagePurges>;
}
