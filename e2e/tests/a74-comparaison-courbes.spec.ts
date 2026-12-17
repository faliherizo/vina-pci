// Annexe 7.00, critères prouvés ici : A.1.7.2 (matrice e2e/donnees/exigences-fonctionnelles.json).
import { expect, test, type APIRequestContext, type Locator, type Page } from "../src/session";
import {
  catalogueFixe, creerPatient, declarerCas, designerProgrammes, installationFixe, valeurDuCatalogue,
} from "../src/api";
import { libelleValeur } from "../src/aides";
import { verifierConformite } from "../src/conformite";
import { A74, ST02, ST03 } from "../src/donnees";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.2.2

const JOUR_MS = 24 * 3600 * 1000;

/** Jour propre au tir, entre 2020 et 2025 : les cas d'un autre tir ne tombent pas le même jour dans la même installation. */
function jourDuTir(decalage: number): string {
  const jour = Date.UTC(2020, 0, 2) + ((Math.floor(Date.now() / 1000) % 2000) + decalage) * JOUR_MS;
  return new Date(jour).toISOString().slice(0, 10);
}

interface Preparation { readonly installation: string; readonly premierJour: string; readonly secondJour: string }

/** Les deux programmes et une installation fixe propre à la largeur (Arrange par l'API) ; rend les identifiants. */
async function referentiel(request: APIRequestContext, largeur: string) {
  const catalogue = await catalogueFixe(request, A74.tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  const programme = await valeurDuCatalogue({ api: request, tenant: A74.tenant, catalogue }, ST02.programme);
  const compare = await valeurDuCatalogue({ api: request, tenant: A74.tenant, catalogue }, A74.programmeCompare);
  await designerProgrammes(request, A74.tenant, catalogue);
  const fixe = { code: `${A74.installation.prefixeCode}-${largeur}`, nom: `${A74.installation.nom} ${largeur}` };
  const installation = await installationFixe(request, A74.tenant, { ...fixe, unites: [] });
  return { programme, compare, installation, libelle: `${fixe.code} — ${fixe.nom}` };
}

/** Cas des deux jours du tir pour un patient fictif : comptes du jeu de données, par programme. */
async function declarerLesCas(request: APIRequestContext, ids: Awaited<ReturnType<typeof referentiel>>, jours: Omit<Preparation, "installation">) {
  const patientId = (await creerPatient(request, A74.tenant, A74.patient)).id;
  const demandes = (["premierJour", "secondJour"] as const).flatMap((cle) => [
    ...Array.from({ length: A74.cas[cle].programme }, () => ({ programmeId: ids.programme, debut: jours[cle] })),
    ...Array.from({ length: A74.cas[cle].compare }, () => ({ programmeId: ids.compare, debut: jours[cle] })),
  ]);
  for (const demande of demandes) await declarerCas(request, A74.tenant, { ...demande, patientId, installationId: ids.installation });
}

/** Référentiel, jours du tir et, pour la comparaison seulement, les cas (le second test ne déclare rien : comptes du premier intacts). */
async function preparer(request: APIRequestContext, largeur: string, avecCas: boolean): Promise<Preparation> {
  const ids = await referentiel(request, largeur);
  const jours = { premierJour: jourDuTir(0), secondJour: jourDuTir(1) };
  if (avecCas) await declarerLesCas(request, ids, jours);
  return { installation: ids.libelle, ...jours };
}

/** Mode « Un autre programme » (ST-35) puis le programme comparé. */
async function comparerAuProgramme(formulaire: Locator, compare: string): Promise<void> {
  await formulaire.getByLabel("Comparer avec").selectOption({ label: "Un autre programme" });
  await formulaire.getByLabel("Programme comparé").selectOption({ label: compare });
}

/** Courbe journalière du programme de ST-02 sur l'installation et les deux jours du tir, comparée ou non. */
async function tracer(page: Page, preparation: Preparation, compare: string | null): Promise<void> {
  await page.goto("/analytique/rapports");
  const formulaire = page.getByRole("form", { name: "Courbe épidémique" });
  await formulaire.getByLabel("Programme de surveillance").selectOption({ label: libelleValeur(ST02.programme) });
  if (compare !== null) await comparerAuProgramme(formulaire, compare);
  await formulaire.getByLabel("Installation").selectOption({ label: preparation.installation });
  await formulaire.getByLabel("Premier jour").fill(preparation.premierJour);
  await formulaire.getByLabel("Dernier jour").fill(preparation.secondJour);
  await formulaire.getByLabel("Pas").selectOption("JOUR");
  await formulaire.getByRole("button", { name: "Tracer la courbe" }).click();
}

/** A.7.3 / A.7.4 — courbes de tendance comparées ; scénarios : e2e/scenarios/a74-comparaison-courbes.md. */
test.describe("A.7.4 — comparaison de courbes de tendance", () => {
  test("deux programmes se comparent pas par pas sur la même période", async ({ page, request }, infos) => {
    // Arrange
    const preparation = await preparer(request, infos.project.name.replace("largeur-", ""), true);

    // Act
    await tracer(page, preparation, libelleValeur(A74.programmeCompare));

    // Assert
    const tableau = page.getByRole("table", { name: A74.attendus.tableau });
    const { premierJour, secondJour } = A74.cas;
    await expect(tableau.getByRole("row", { name: `${preparation.premierJour} ${String(premierJour.programme)} ${String(premierJour.compare)}` }))
      .toBeVisible();
    await expect(tableau.getByRole("row", { name: `${preparation.secondJour} ${String(secondJour.programme)} ${String(secondJour.compare)}` }))
      .toBeVisible();
    await verifierConformite(page);
  });

  test("sans programme comparé, la courbe reste seule", async ({ page, request }, infos) => {
    // Arrange
    const preparation = await preparer(request, infos.project.name.replace("largeur-", ""), false);

    // Act
    await tracer(page, preparation, null);

    // Assert
    await expect(page.getByRole("table", { name: "Cas par pas de la période" })).toBeVisible();
    await expect(page.getByRole("table", { name: A74.attendus.tableau })).toHaveCount(0);
  });
});
