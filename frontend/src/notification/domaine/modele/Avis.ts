/** Avis dans l'application (ST-32) : type, vue vers laquelle il mène, moment, état « lu » de l'utilisateur. */
export interface Avis {
  readonly id: string;
  readonly type: string;
  readonly chemin: string;
  readonly emisLe: string;
  readonly lu: boolean;
}

export interface PageAvis {
  readonly elements: readonly Avis[];
  readonly page: number;
  readonly totalPages: number;
  readonly total: number;
}

/** Libellé du compteur : au-delà de 99, « 99+ » garde la cible compacte dans l'en-tête. */
export function compteurAffiche(nombre: number): string {
  return nombre > 99 ? "99+" : String(nombre);
}
