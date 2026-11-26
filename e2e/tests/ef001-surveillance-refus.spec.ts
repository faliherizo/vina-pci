import { expect, test, type APIRequestContext } from "../src/session";
import { creerPatientAuNam, declarerCas, installationFixe, nomUnique, valeurUnique } from "../src/api";
import { joursAvant, libelleValeur } from "../src/aides";
import { verifierConformite } from "../src/conformite";
import { EF001, ST02 } from "../src/donnees";
import { envoyerDemande, preparerCibles, programmeFixe, une, type Preparations } from "../src/refus";

const { proprietaire } = EF001.organisations;

function patient(api: APIRequestContext): Promise<string> {
  return creerPatientAuNam(api, proprietaire, { nom: nomUnique(EF001.patient.nom), prenom: EF001.patient.prenom,
    dateNaissance: EF001.patient.dateNaissance, nam: valeurUnique(EF001.patient.gabaritNam) });
}

/** Cibles des refus : patient, programme, installation, cas déclaré, lendemain ; chacune préparée une fois par tir. */
function preparations(api: APIRequestContext): Preparations {
  const cibles = { patient: une(() => patient(api)), programme: une(() => programmeFixe(api, proprietaire)),
    installation: une(() => installationFixe(api, proprietaire, { ...EF001.installation, unites: [] })) };
  return {
    ...cibles,
    cas: async () => declarerCas(api, proprietaire, { patientId: await cibles.patient(), programmeId: await cibles.programme(),
      installationId: await cibles.installation(), debut: joursAvant(EF001.joursAvantCas) }),
    demain: () => Promise.resolve(joursAvant(-1)),
  };
}

/**
 * EF-001, EF-002, EF-005, EF-019, EF-021 — refus et cas limites des cas de surveillance, des définitions et des éclosions : validation
 * par champ (400), droit refusé (403), élément inexistant ou d'une autre organisation (404) ; scénarios : e2e/scenarios/refus-par-exigence.md.
 */
test.describe("EF-001, EF-005, EF-019 — surveillance et éclosions : refus et limites", () => {
  for (const refus of EF001.refus) {
    test(`${refus.exigence} — ${refus.action} → ${String(refus.statut)}`, async ({ request }) => {
      // Arrange
      const cibles = await preparerCibles(refus, preparations(request));

      // Act
      const reponse = await envoyerDemande(request, EF001.organisations, { refus, cibles });

      // Assert
      expect(reponse.status()).toBe(refus.statut);
      expect(await reponse.json()).toMatchObject(refus.attendu);
    });
  }

  test("EF-001 — un cas daté du lendemain est refusé dans la modale, sous la date de début", async ({ page, request }) => {
    // Arrange
    await programmeFixe(request, proprietaire);
    await installationFixe(request, proprietaire, { ...EF001.installation, unites: [] });
    await page.goto(`/patients/${await patient(request)}`);
    await page.getByRole("button", { name: "Déclarer un cas" }).click();
    const declaration = page.getByRole("dialog");
    await declaration.getByLabel("Programme").selectOption({ label: libelleValeur(ST02.programme) });
    await declaration.getByLabel("Installation").selectOption({ label: libelleValeur({ code: EF001.installation.code,
      libelle: EF001.installation.nom }) });
    await declaration.getByLabel("Date de début").fill(joursAvant(-1));

    // Act
    await declaration.getByRole("button", { name: "Enregistrer le cas" }).click();

    // Assert
    await expect(declaration.getByText(EF001.ecran.debutFutur)).toBeVisible();
    await expect(page.getByRole("dialog")).toBeVisible();
    await verifierConformite(page);
  });
});
