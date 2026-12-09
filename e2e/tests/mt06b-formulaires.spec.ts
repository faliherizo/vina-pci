// Annexe 7.00, critères prouvés ici : A.1.2.7 (matrice e2e/donnees/exigences-fonctionnelles.json).
// Catalogue de travail, exigences prouvées ici : EFT-003 (matrice e2e/donnees/exigences-catalogue.json).
import { expect, test, type APIRequestContext } from "../src/session";
import {
  ADRESSE_API, catalogueFixe, creerPatientAuNam, installationFixe, jeton, jetonSujet, nomUnique, valeurDuCatalogue, valeurUnique,
} from "../src/api";
import { verifierConformite } from "../src/conformite";
import { allerJusqua } from "../src/listes";
import { MT06B } from "../src/donnees";

/** Formulaire « ISO » créé par l'API (auteur : jeton de développement), publié par l'approbateur fictif ; rend son identifiant. */
async function formulairePublie(request: APIRequestContext, code: string): Promise<string> {
  const sites = await catalogueFixe(request, MT06B.tenant, MT06B.catalogue.code, MT06B.catalogue.libelle);
  await valeurDuCatalogue({ api: request, tenant: MT06B.tenant, catalogue: sites }, MT06B.site);
  const creation = await request.post(`${ADRESSE_API}/api/v1/configuration/formulaires`, { headers: { Authorization: `Bearer ${jeton(MT06B.tenant)}` },
    data: { code, libelles: { "fr-CA": MT06B.formulaire.libelle }, champs: [{ code: "site", libelles: { "fr-CA": "Site" }, type: "LISTE",
      estObligatoire: true, catalogueId: sites }, { code: "delai", libelles: { "fr-CA": "Délai" }, type: "NOMBRE", minimum: 0, maximum: 90 }] } });
  expect(creation.status()).toBe(201);
  const id = ((await creation.json()) as { id: string }).id;
  const publication = await request.post(`${ADRESSE_API}/api/v1/configuration/formulaires/${id}/publication`, {
    headers: { Authorization: `Bearer ${jetonSujet(MT06B.tenant, MT06B.approbateur)}` }, data: {} });
  expect(publication.status()).toBe(204);
  return id;
}

test.describe("MT-06 b — formulaires d'événement", () => {
  test("un événement saisi dans la fiche avec le formulaire publié s'affiche avec sa version (CA-1)", async ({ page, request }) => {
    // Arrange
    await formulairePublie(request, valeurUnique(MT06B.formulaire.gabaritCode));
    await installationFixe(request, MT06B.tenant, { ...MT06B.installation, unites: [] });
    const patient = await creerPatientAuNam(request, MT06B.tenant, { nom: nomUnique(MT06B.patient.nom), prenom: MT06B.patient.prenom,
      dateNaissance: MT06B.patient.dateNaissance, nam: valeurUnique(MT06B.patient.gabaritNam) });
    await page.goto(`/patients/${patient}`);
    const section = page.getByRole("region", { name: "Événements" });
    await section.getByRole("button", { name: "Saisir un événement" }).click();
    const modale = page.getByRole("dialog");
    await modale.getByLabel("Formulaire").selectOption({ label: MT06B.formulaire.libelle });
    await modale.getByLabel("Installation").selectOption({ label: `${MT06B.installation.code} — ${MT06B.installation.nom}` });
    await modale.getByLabel("Moment").fill(MT06B.moment);
    await modale.getByLabel("Site (obligatoire)").selectOption({ label: `${MT06B.site.code} — ${MT06B.site.libelle}` });
    await modale.getByLabel("Délai").fill("5");
    await verifierConformite(page);

    // Act
    await modale.getByRole("button", { name: "Enregistrer l'événement" }).click();

    // Assert
    await expect(page.getByRole("dialog")).toBeHidden();
    const ligne = section.getByRole("row").filter({ hasText: `${MT06B.formulaire.libelle} (version 1)` });
    await expect(ligne).toContainText(`Site : ${MT06B.site.code} — ${MT06B.site.libelle}`);
    await verifierConformite(page);
  });

  test("l'auteur d'un brouillon ne peut pas le publier (CA-3)", async ({ page }) => {
    // Arrange
    const code = valeurUnique(MT06B.formulaire.gabaritCode);
    await page.goto("/administration/formulaires");
    await page.getByRole("button", { name: "Nouveau formulaire" }).click();
    const modale = page.getByRole("dialog");
    await modale.getByLabel("Code", { exact: true }).fill(code);
    await modale.getByLabel("Libellé (français)").fill(MT06B.formulaire.libelle);
    await modale.getByLabel("Code du champ").fill("date");
    await modale.getByLabel("Libellé du champ").fill("Date");
    await modale.getByLabel("Type").selectOption("DATE");
    await verifierConformite(page);
    await modale.getByRole("button", { name: "Enregistrer le formulaire" }).click();
    await expect(page.getByRole("dialog")).toBeHidden();
    // La liste est paginée : les formulaires des tirs précédents peuvent repousser le nouveau au-delà de la première page.
    const publier = page.getByRole("button", { name: `Publier ${code}` });
    await allerJusqua(page.getByRole("main"), publier);

    // Act
    await publier.click();

    // Assert
    await expect(page.getByRole("row", { name: new RegExp(`^${code} `) }).getByRole("alert")).toContainText(MT06B.attendus.publicationParAuteur);
    await verifierConformite(page);
  });
});
