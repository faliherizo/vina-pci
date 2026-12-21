import { describe, expect, it } from "vitest";

/**
 * Toutes les familles de clés de cache du client (`<module>/application/cle`). La règle d'isolation (ADR 0004, MT-07) se vérifie sur
 * la clé produite : une donnée mise en cache sous un tenant ne doit jamais être servie à un autre.
 */
const MODULES = import.meta.glob<Record<string, unknown>>(["../*/application/cle/*.ts", "!../**/*.test.ts"], { eager: true });

type FabriqueCle = (...parametres: unknown[]) => readonly unknown[];
interface Famille { readonly nom: string; readonly fabriques: Readonly<Record<string, FabriqueCle>> }

const TENANT = "tenant-sous-test";
/** Valeur de tout autre paramètre : un objet de filtres plausible suffit, la règle ne porte que sur le préfixe. */
const PARAMETRE = { recherche: "x", statut: "ACTIF", installations: ["i"] };

/** Seule exception documentée : les lectures de la page de connexion précèdent toute session, donc tout tenant. */
const AVANT_SESSION: Readonly<Record<string, readonly string[]>> = {
  clesIdentite: ["profilsConnexion", "fournisseurIdentite", "retourOrganisation", "organisations", "organisation"],
};

/** Une famille de la console de l'éditeur n'a pas de tenant : elle est préfixée de la portée plateforme (ADR 0011). */
function estPlateforme(famille: Famille): boolean {
  return famille.nom.endsWith("Plateforme");
}

function familles(): readonly Famille[] {
  return Object.values(MODULES).flatMap((module) =>
    Object.entries(module).map(([nom, fabriques]) => ({ nom, fabriques: fabriques as Record<string, FabriqueCle> })));
}

function cle(famille: Famille, fabrique: FabriqueCle): readonly unknown[] {
  const autres = Array.from({ length: Math.max(0, fabrique.length - 1) }, () => PARAMETRE);
  return estPlateforme(famille) ? fabrique(PARAMETRE, ...autres) : fabrique(TENANT, ...autres);
}

function cles(famille: Famille): readonly (readonly [string, readonly unknown[]])[] {
  return Object.entries(famille.fabriques).map(([nom, fabrique]) => [nom, cle(famille, fabrique)] as const);
}

function avantSession(famille: Famille, nom: string): boolean {
  return (AVANT_SESSION[famille.nom] ?? []).includes(nom);
}

function clesDeSession(famille: Famille): readonly (readonly [string, readonly unknown[]])[] {
  return cles(famille).filter(([nom]) => !avantSession(famille, nom));
}

/** Fabrique nommée d'une famille : son absence est une erreur du test, pas un cas à traiter. */
function fabrique(famille: Famille, nom: string): FabriqueCle {
  const trouvee = famille.fabriques[nom];
  if (trouvee === undefined) throw new Error(`${famille.nom}.${nom} est absente`);
  return trouvee;
}

const FAMILLES = familles();

function familleNommee(nom: string): Famille {
  const trouvee = FAMILLES.find((candidate) => candidate.nom === nom);
  if (trouvee === undefined) throw new Error(`${nom} est absente`);
  return trouvee;
}
const DU_TENANT = FAMILLES.filter((famille) => !estPlateforme(famille)).map((famille) => [famille.nom, famille] as const);
const DE_LA_PLATEFORME = FAMILLES.filter(estPlateforme).map((famille) => [famille.nom, famille] as const);
const AVEC_TOUT = FAMILLES.filter((famille) => "tout" in famille.fabriques).map((famille) => [famille.nom, famille] as const);

describe("clés de cache", () => {
  it("couvre chaque module qui déclare des clés", () => {
    // Act
    const nombre = FAMILLES.length;

    // Assert
    expect(nombre).toBeGreaterThanOrEqual(25);
  });

  it.each(DU_TENANT)("préfixe chaque clé de session de « %s » de son module puis du tenant", (_nom, famille) => {
    // Arrange
    const module = clesDeSession(famille)[0]?.[1][0];
    const attendus = clesDeSession(famille).map(([nom]) => [nom, [module, TENANT]]);

    // Act
    const prefixes = clesDeSession(famille).map(([nom, valeur]) => [nom, valeur.slice(0, 2)]);

    // Assert
    expect(prefixes).toEqual(attendus);
  });

  it("range les lectures d'avant la session sous « identite / connexion », hors de tout tenant", () => {
    // Arrange
    const famille = familleNommee("clesIdentite");

    // Act
    const prefixes = cles(famille).filter(([nom]) => avantSession(famille, nom)).map(([, valeur]) => valeur.slice(0, 2));

    // Assert
    expect(prefixes).toEqual(Array.from({ length: 5 }, () => ["identite", "connexion"]));
  });

  it.each(DE_LA_PLATEFORME)("préfixe chaque clé de « %s » de la portée plateforme, sans tenant", (_nom, famille) => {
    // Arrange
    const attendus = cles(famille).map(([nom]) => [nom, "plateforme"]);

    // Act
    const premiers = cles(famille).map(([nom, valeur]) => [nom, valeur[0]]);

    // Assert
    expect(premiers).toEqual(attendus);
  });

  it.each(FAMILLES.map((famille) => [famille.nom, famille] as const))("donne une clé distincte à chaque lecture de « %s »", (_nom, famille) => {
    // Act
    const distinctes = new Set(cles(famille).map(([, valeur]) => JSON.stringify(valeur)));

    // Assert
    expect(distinctes.size).toBe(Object.keys(famille.fabriques).length);
  });

  it.each(AVEC_TOUT)("range chaque clé de « %s » sous sa clé « tout », que l'invalidation globale atteint", (_nom, famille) => {
    // Arrange
    const tout = JSON.stringify(cle(famille, fabrique(famille, "tout"))).slice(0, -1);

    // Act
    const horsTout = clesDeSession(famille).filter(([, valeur]) => !JSON.stringify(valeur).startsWith(tout)).map(([nom]) => nom);

    // Assert
    expect(horsTout).toEqual([]);
  });
});
