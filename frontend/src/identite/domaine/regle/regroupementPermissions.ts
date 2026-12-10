/** Permissions d'une même fonctionnalité (le module qui les déclare, ADR 0007), triées par code. */
export interface GroupePermissions {
  readonly fonctionnalite: string;
  readonly permissions: readonly string[];
}

/** Fonctionnalité d'une permission : le préfixe de son code (« surveillance » pour « surveillance.lire »). */
export function fonctionnaliteDe(code: string): string {
  const point = code.indexOf(".");
  return point < 0 ? code : code.slice(0, point);
}

/** Regroupe les permissions par fonctionnalité, fonctionnalités et permissions dans l'ordre des codes (ST-69). */
export function regrouperParFonctionnalite(codes: readonly string[]): readonly GroupePermissions[] {
  const groupes = new Map<string, readonly string[]>();
  [...codes].sort().forEach((code) => {
    const fonctionnalite = fonctionnaliteDe(code);
    groupes.set(fonctionnalite, [...(groupes.get(fonctionnalite) ?? []), code]);
  });
  return [...groupes].map(([fonctionnalite, permissions]) => ({ fonctionnalite, permissions }));
}

/** Nombre de fonctionnalités distinctes auxquelles des permissions donnent accès. */
export function nombreDeFonctionnalites(codes: readonly string[]): number {
  return new Set(codes.map(fonctionnaliteDe)).size;
}
