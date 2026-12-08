import { expect, test, type APIRequestContext } from "../src/session";
import { ADRESSE_API, configurerType, jeton, typesIdentifiant } from "../src/api";
import { suffixeProjet } from "../src/aides";
import { filtrerListe } from "../src/listes";
import { verifierConformite } from "../src/conformite";
import { EF027_ACTIVATION as JEU } from "../src/donnees";

const TYPES = `${ADRESSE_API}/api/v1/referentiels/types-identifiant`;

/** Type de sensibilité élevée fixe du projet (créé au premier tir) ; rend son code et son identifiant. */
async function typeDuProjet(request: APIRequestContext, projet: string): Promise<{ readonly code: string; readonly id: string }> {
  const { prefixeCode, libelle, ...parametres } = JEU.type;
  const code = `${prefixeCode}${suffixeProjet(projet)}`;
  await configurerType(request, JEU.tenant, { ...parametres, code, libelles: { "fr-CA": libelle } });
  const id = (await typesIdentifiant(request, JEU.tenant)).find((type) => type.code === code)?.id;
  if (id === undefined) throw new Error(`Type ${code} introuvable après sa création`);
  return { code, id };
}

/** Désactive le type ; un échec laisserait un type sensible actif sur le tenant de démonstration : il est signalé. */
async function desactiver(request: APIRequestContext, id: string): Promise<void> {
  const reponse = await request.post(`${TYPES}/${id}/desactivation`, { headers: { Authorization: `Bearer ${jeton(JEU.tenant)}` } });
  expect(reponse.status(), "désactivation du type sensible").toBe(204);
}

/** Type du projet, inactif (Arrange). */
async function typeInactif(request: APIRequestContext, projet: string): Promise<{ readonly code: string; readonly id: string }> {
  const type = await typeDuProjet(request, projet);
  await desactiver(request, type.id);
  return type;
}

async function etatDu(request: APIRequestContext, id: string) {
  return (await typesIdentifiant(request, JEU.tenant)).find((type) => type.id === id);
}

function activer(request: APIRequestContext, id: string, justification: string) {
  return request.post(`${TYPES}/${id}/activation`, { headers: { Authorization: `Bearer ${jeton(JEU.tenant)}` }, data: { justification } });
}

/**
 * EF-027 — principe de nécessité, cas nominal (le refus sans justification est prouvé par ef027-sensibilite ; l'état inactif à la
 * création, par le BDD `04-parcours-patients`) : un type de sensibilité élevée inactif s'active avec une justification enregistrée et
 * s'affiche « Actif » dans la console ; scénarios : e2e/scenarios/exigences-st62.md.
 */
test.describe("EF-027 — activation justifiée d'un type sensible", () => {
  // Les deux tests partagent le type fixe du projet : ils s'enchaînent.
  test.describe.configure({ mode: "serial" });

  test.afterEach(async ({ request }, infos) => {
    await desactiver(request, (await typeDuProjet(request, infos.project.name)).id);
  });

  test("le type inactif s'active avec sa justification, enregistrée et affichée « Actif » dans la console", async ({ page, request }, infos) => {
    // Arrange
    const { code, id } = await typeInactif(request, infos.project.name);
    const avant = await etatDu(request, id);

    // Act
    const reponse = await activer(request, id, JEU.justification);

    // Assert
    expect(avant).toMatchObject({ estActif: false });
    expect(reponse.status()).toBe(204);
    expect(await etatDu(request, id)).toMatchObject({ estActif: true, justificationActivation: JEU.justification });
    await page.goto("/administration/types-identifiant");
    await filtrerListe(page, code);
    await expect(page.getByRole("row").filter({ hasText: code }).getByRole("cell", { name: JEU.attendus.actif, exact: true })).toBeVisible();
    await verifierConformite(page);
  });

  test("une justification trop courte est refusée sur son champ ; le type reste inactif", async ({ request }, infos) => {
    // Arrange
    const { id } = await typeInactif(request, infos.project.name);

    // Act
    const reponse = await activer(request, id, JEU.justificationTropCourte);

    // Assert
    expect(reponse.status()).toBe(400);
    expect(await reponse.json()).toMatchObject({ erreurs: [{ champ: JEU.attendus.champ, code: JEU.attendus.code }] });
    expect(await etatDu(request, id)).toMatchObject({ estActif: false });
  });
});
