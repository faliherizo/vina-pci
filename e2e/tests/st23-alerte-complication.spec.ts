import { expect, test, type APIRequestContext } from "../src/session";
import { ADRESSE_API, creerPatientAuNam, installationFixe, jeton, jetonSujet, nomUnique, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { ST23 } from "../src/donnees";

const ENTETES = { Authorization: `Bearer ${jeton(ST23.tenant)}` };

interface Boite { readonly elements: readonly { readonly type: string; readonly destinataire: string }[] }

/** Formulaire propre au tir, publié par l'approbateur fictif. */
async function formulairePublie(request: APIRequestContext): Promise<{ readonly id: string; readonly code: string }> {
  const code = valeurUnique(ST23.formulaire.gabaritCode);
  const creation = await request.post(`${ADRESSE_API}/api/v1/configuration/formulaires`, { headers: ENTETES, data: { code,
    libelles: { "fr-CA": ST23.formulaire.libelle }, champs: [{ code: ST23.formulaire.champ.code, libelles: { "fr-CA": ST23.formulaire.champ.libelle },
      type: "TEXTE" }] } });
  expect(creation.status()).toBe(201);
  const id = ((await creation.json()) as { id: string }).id;
  const publication = await request.post(`${ADRESSE_API}/api/v1/configuration/formulaires/${id}/publication`, {
    headers: { Authorization: `Bearer ${jetonSujet(ST23.tenant, ST23.approbateur)}` }, data: {} });
  expect(publication.status()).toBe(204);
  return { id, code };
}

/** Destinataire unique du type « Complication saisie » ; les autres types du tenant sont conservés. */
async function destinataireUnique(request: APIRequestContext): Promise<string> {
  const adresse = valeurUnique(ST23.gabaritDestinataire);
  const chemin = `${ADRESSE_API}/api/v1/notifications/destinataires`;
  const actuels = ((await (await request.get(chemin, { headers: ENTETES })).json()) as { destinataires: Record<string, string[]> }).destinataires;
  const reponse = await request.post(chemin, { headers: ENTETES, data: { destinataires: { ...actuels, COMPLICATION: [adresse] } } });
  expect(reponse.status()).toBe(204);
  return adresse;
}

async function saisir(request: APIRequestContext, formulaire: string): Promise<void> {
  const installation = await installationFixe(request, ST23.tenant, { ...ST23.installation, unites: [] });
  const patient = await creerPatientAuNam(request, ST23.tenant, { nom: nomUnique(ST23.patient.nom), prenom: ST23.patient.prenom,
    dateNaissance: ST23.patient.dateNaissance, nam: valeurUnique(ST23.patient.gabaritNam) });
  const saisie = await request.post(`${ADRESSE_API}/api/v1/patients/${patient}/evenements`, { headers: ENTETES, data: { formulaireId: formulaire,
    installationId: installation, moment: ST23.moment, valeurs: { [ST23.formulaire.champ.code]: ST23.valeur } } });
  expect(saisie.status()).toBe(201);
}

async function recues(request: APIRequestContext, adresse: string): Promise<readonly string[]> {
  const boite = (await (await request.get(`${ADRESSE_API}/api/v1/notifications`, { headers: ENTETES })).json()) as Boite;
  return boite.elements.filter((envoi) => envoi.destinataire === adresse).map((envoi) => envoi.type);
}

/**
 * ST-23 (A.4.12) — la désignation vaut pour tout le tenant : scénarios en série, à une seule largeur (la mise en page de l'écran est
 * vérifiée aux quatre largeurs par `ecrans.spec.ts`).
 */
test.describe.serial("ST-23 — alerte sur complication", () => {
  test.skip(({ viewport }) => viewport?.width !== 1280, "désignation commune au tenant : une seule largeur");

  test("un formulaire désigné à l'écran prévient le destinataire à chaque saisie (CA-1, CA-4)", async ({ page, request }) => {
    // Arrange
    test.slow();
    const formulaire = await formulairePublie(request);
    let adresse = "";
    await page.goto("/administration/alertes-complication");
    const choix = page.getByLabel(`${formulaire.code} — ${ST23.formulaire.libelle}`);
    const coches = page.getByRole("checkbox", { checked: true });
    for (const coche of (await coches.all()).reverse()) await coche.uncheck();
    await choix.check();
    await page.getByRole("button", { name: "Enregistrer la désignation" }).click();
    await expect(page.getByText(ST23.attendus.designee)).toBeVisible();
    await verifierConformite(page);

    // Act
    await expect(async () => {
      // MT-08 réécrit les destinataires du tenant : une interférence se rejoue avec une adresse neuve.
      adresse = await destinataireUnique(request);
      await saisir(request, formulaire.id);
      expect(await recues(request, adresse)).toEqual(["COMPLICATION"]);
    }).toPass({ timeout: 60_000 });

    // Assert
    await page.reload();
    await expect(choix).toBeChecked();
    await page.goto("/administration/notifications");
    await expect(page.getByRole("row").filter({ hasText: adresse })).toContainText(ST23.attendus.type);
    await verifierConformite(page);
  });

  test("un formulaire non désigné ne prévient personne (CA-2)", async ({ request }) => {
    // Arrange
    const formulaire = await formulairePublie(request);
    const adresse = await destinataireUnique(request);

    // Act
    await saisir(request, formulaire.id);

    // Assert
    expect(await recues(request, adresse)).toEqual([]);
  });
});
