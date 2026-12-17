import { expect, test, type APIRequestContext, type Locator, type Page } from "../src/session";
import {
  catalogueFixe, creerPatient, declarerCas, designerProgrammes, installationFixe, valeurDuCatalogue,
} from "../src/api";
import { libelleValeur } from "../src/aides";
import { verifierConformite } from "../src/conformite";
import { ST02, ST03, ST35 } from "../src/donnees";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.1.2, B.2.2

const JOUR_MS = 24 * 3600 * 1000;

/**
 * Jour propre au tir et au test (décalage distinct par test), entre 2021 et 2025, jamais un 29 février : son année précédente tombe le
 * même jour du même mois. Les cas d'un autre test ou d'un autre tir ne tombent pas le même jour dans la même installation.
 */
function jourDuTir(decalage: number): string {
  const jour = new Date(Date.UTC(2021, 0, 2) + ((Math.floor(Date.now() / 1000) + decalage) % 1800) * JOUR_MS).toISOString().slice(0, 10);
  return jour.endsWith("-02-29") ? jour.replace("-02-29", "-02-28") : jour;
}

function anneePrecedente(jour: string): string {
  return `${String(Number(jour.slice(0, 4)) - 1)}${jour.slice(4)}`;
}

interface Preparation { readonly libelles: readonly string[]; readonly jour: string }

/** Programme de ST-02 et deux installations fixes propres à la largeur (Arrange par l'API) ; rend les identifiants et libellés. */
async function referentiel(request: APIRequestContext, largeur: string) {
  const catalogue = await catalogueFixe(request, ST35.tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  const programme = await valeurDuCatalogue({ api: request, tenant: ST35.tenant, catalogue }, ST02.programme);
  await designerProgrammes(request, ST35.tenant, catalogue);
  const fixes = ST35.installations.map((installation) => ({ code: `${installation.prefixeCode}-${largeur}`,
    nom: `${installation.nom} ${largeur}` }));
  const ids = await Promise.all(fixes.map((fixe) => installationFixe(request, ST35.tenant, { ...fixe, unites: [] })));
  return { programme, ids, libelles: fixes.map((fixe) => `${fixe.code} — ${fixe.nom}`) };
}

/** Cas du jour du tir dans les deux installations, et du même jour un an plus tôt dans la première : comptes du jeu de données. */
async function preparer(request: APIRequestContext, largeur: string, decalage: number): Promise<Preparation> {
  const { programme, ids, libelles } = await referentiel(request, largeur);
  const jour = jourDuTir(decalage);
  const patientId = (await creerPatient(request, ST35.tenant, ST35.patient)).id;
  const [premiere = "", seconde = ""] = ids;
  const demandes = [
    ...Array.from({ length: ST35.cas.jour.premiere }, () => ({ installationId: premiere, debut: jour })),
    ...Array.from({ length: ST35.cas.jour.seconde }, () => ({ installationId: seconde, debut: jour })),
    ...Array.from({ length: ST35.cas.anneePrecedente.premiere }, () => ({ installationId: premiere, debut: anneePrecedente(jour) })),
  ];
  for (const demande of demandes) await declarerCas(request, ST35.tenant, { ...demande, patientId, programmeId: programme });
  return { libelles, jour };
}

async function cocher(formulaire: Locator, libelles: readonly string[]): Promise<void> {
  for (const libelle of libelles) await formulaire.getByRole("checkbox", { name: libelle }).check();
}

/** Courbe journalière du programme de ST-02 sur le jour du tir, comparée selon le mode choisi. */
async function remplir(page: Page, preparation: Preparation, mode: string) {
  await page.goto("/analytique/rapports");
  const formulaire = page.getByRole("form", { name: "Courbe épidémique" });
  await formulaire.getByLabel("Programme de surveillance").selectOption({ label: libelleValeur(ST02.programme) });
  await formulaire.getByLabel("Comparer avec").selectOption({ label: mode });
  await formulaire.getByLabel("Premier jour").fill(preparation.jour);
  await formulaire.getByLabel("Dernier jour").fill(preparation.jour);
  await formulaire.getByLabel("Pas").selectOption("JOUR");
  return formulaire;
}

/** ST-35 — réponse C-67 (A.7.4) ; récit : docs/SQO-2627-034-L_Dossier_Analyse/05_stories/ST-35/01_story_et_analyse.md. */
test.describe("ST-35 — comparaison de courbes : année précédente et plusieurs installations", () => {
  test("la courbe d'une installation se superpose à celle de l'année précédente, pas par pas", async ({ page, request }, infos) => {
    // Arrange
    const preparation = await preparer(request, infos.project.name.replace("largeur-", ""), 0);
    const formulaire = await remplir(page, preparation, "La même période l'année précédente");
    await formulaire.getByLabel("Installation", { exact: true }).selectOption({ label: preparation.libelles[0] ?? "" });

    // Act
    await formulaire.getByRole("button", { name: "Tracer la courbe" }).click();

    // Assert
    const tableau = page.getByRole("table", { name: ST35.attendus.tableau });
    await expect(tableau.getByRole("row", { name: `${preparation.jour} ${String(ST35.cas.jour.premiere)} `
      + String(ST35.cas.anneePrecedente.premiere) })).toBeVisible();
    await expect(tableau.getByRole("columnheader", { name: `Du ${anneePrecedente(preparation.jour)} au ${anneePrecedente(preparation.jour)}` }))
      .toBeVisible();
    await verifierConformite(page);
  });

  test("plusieurs installations se comparent sur la même période", async ({ page, request }, infos) => {
    // Arrange
    const preparation = await preparer(request, infos.project.name.replace("largeur-", ""), 700);
    const formulaire = await remplir(page, preparation, "D'autres installations de ma portée");
    await cocher(formulaire, preparation.libelles);

    // Act
    await formulaire.getByRole("button", { name: "Tracer la courbe" }).click();

    // Assert
    const tableau = page.getByRole("table", { name: ST35.attendus.tableau });
    await expect(tableau.getByRole("row", { name: `${preparation.jour} ${String(ST35.cas.jour.premiere)} ${String(ST35.cas.jour.seconde)}` }))
      .toBeVisible();
    await verifierConformite(page);
  });

  /** ST-72 (réponse E-133) : au-delà de six installations, des petits multiples à la même échelle, doublés du tableau. */
  test("tous les hôpitaux se comparent entre eux, en petits multiples au-delà de six", async ({ page, request }, infos) => {
    // Arrange
    const largeur = infos.project.name.replace("largeur-", "");
    const { comparaisonEtendue } = ST35;
    const fixes = Array.from({ length: comparaisonEtendue.nombre }, (_, rang) => ({
      code: `${comparaisonEtendue.prefixeCode}-${String(rang + 1)}-${largeur}`, nom: `${comparaisonEtendue.nom} ${String(rang + 1)} ${largeur}` }));
    await Promise.all(fixes.map((fixe) => installationFixe(request, ST35.tenant, { ...fixe, unites: [] })));
    const preparation = { libelles: fixes.map((fixe) => `${fixe.code} — ${fixe.nom}`), jour: jourDuTir(1400) };
    await referentiel(request, largeur);
    const formulaire = await remplir(page, preparation, "D'autres installations de ma portée");
    await cocher(formulaire, preparation.libelles);

    // Act
    await formulaire.getByRole("button", { name: "Tracer la courbe" }).click();

    // Assert
    const multiples = page.locator(".petits-multiples");
    await expect(page.getByText(ST35.attendus.petitsMultiples)).toBeVisible();
    await expect(multiples.getByRole("listitem")).toHaveCount(comparaisonEtendue.nombre);
    await expect(page.getByRole("table", { name: ST35.attendus.tableau }).getByRole("columnheader")).toHaveCount(comparaisonEtendue.nombre + 1);
    await verifierConformite(page);
  });

  test("une seule installation cochée est refusée sur le groupe des installations", async ({ page, request }, infos) => {
    // Arrange
    const preparation = await preparer(request, infos.project.name.replace("largeur-", ""), 1400);
    const formulaire = await remplir(page, preparation, "D'autres installations de ma portée");
    await cocher(formulaire, preparation.libelles.slice(0, 1));

    // Act
    await formulaire.getByRole("button", { name: "Tracer la courbe" }).click();

    // Assert
    await expect(formulaire.getByRole("group", { name: "Installations comparées (de 2 à 50)" })).toContainText(ST35.attendus.erreurNombre);
    await expect(page.getByRole("table", { name: ST35.attendus.tableau })).toHaveCount(0);
    await verifierConformite(page);
  });
});
