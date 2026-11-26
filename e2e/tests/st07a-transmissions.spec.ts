import { expect, test, type APIRequestContext } from "../src/session";
import {
  ADRESSE_API, casDeclaresDuPatient, catalogueFixe, creerPatientAuNam, deciderCas, declarerCas, designerProgrammes, installationFixe,
  jeton, nomUnique, valeurDuCatalogue, valeurUnique,
} from "../src/api";
import { libelleValeur } from "../src/aides";
import { verifierConformite } from "../src/conformite";
import { ST02, ST03, ST07A } from "../src/donnees";

interface Workflow { readonly programme: string; readonly confirme: string; readonly motif: string }

/**
 * Catalogues et workflow identiques à ceux de ST-02 (mêmes codes, même état initial, mêmes transitions) : configurer l'un ne défait
 * jamais l'autre, quel que soit l'ordre d'exécution.
 */
async function preparerWorkflow(api: APIRequestContext): Promise<Workflow> {
  const tenant = ST07A.tenant;
  const autorisation = { Authorization: `Bearer ${jeton(tenant)}` };
  const programmes = await catalogueFixe(api, tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  const programme = await valeurDuCatalogue({ api, tenant, catalogue: programmes }, ST02.programme);
  await designerProgrammes(api, tenant, programmes);
  const etats = await catalogueFixe(api, tenant, ST02.catalogues.etats.code, ST02.catalogues.etats.libelle);
  const initial = await valeurDuCatalogue({ api, tenant, catalogue: etats }, ST02.etats.initial);
  const confirme = await valeurDuCatalogue({ api, tenant, catalogue: etats }, ST02.etats.confirme);
  const exclu = await valeurDuCatalogue({ api, tenant, catalogue: etats }, ST02.etats.exclu);
  const motifs = await catalogueFixe(api, tenant, ST02.catalogues.motifs.code, ST02.catalogues.motifs.libelle);
  const motif = await valeurDuCatalogue({ api, tenant, catalogue: motifs }, ST02.motif);
  await api.post(`${ADRESSE_API}/api/v1/surveillance/parametres/workflow/catalogues`, { headers: autorisation,
    data: { catalogueEtatsId: etats, catalogueMotifsId: motifs } });
  const regles = await api.post(`${ADRESSE_API}/api/v1/surveillance/parametres/workflow/regles`, { headers: autorisation,
    data: { etatInitialId: initial, transitions: [{ departId: initial, arriveeId: confirme }, { departId: initial, arriveeId: exclu }] } });
  expect(regles.status()).toBe(204);
  return { programme, confirme, motif };
}

/** Transmissions récentes visant ce cas (les largeurs s'exécutent en parallèle : le total seul ne prouverait rien). */
async function transmissionsDuCas(api: APIRequestContext, cas: string): Promise<{ statut: string; destination: string }[]> {
  const reponse = await api.get(`${ADRESSE_API}/api/v1/transmissions?page=1&taille=50`, { headers: { Authorization: `Bearer ${jeton(ST07A.tenant)}` } });
  return ((await reponse.json()) as { elements: { objet: string; nature: string; statut: string; destination: string }[] }).elements
    .filter((transmission) => transmission.nature === "CAS" && transmission.objet === cas);
}

test.describe("ST-07 a — transmissions vers SI-SPIN", () => {
  test("le déclencheur désigné dans l'interface prépare une transmission en attente à la décision d'un cas (règle 1, CA-1, CA-2 bis ; "
    + "ST-28 CA-5)",
    async ({ page, request }) => {
      // Arrange
      const workflow = await preparerWorkflow(request);
      await page.goto("/administration/transmissions");
      await page.getByLabel("État déclencheur").selectOption({ label: libelleValeur(ST02.etats.confirme) });
      await page.getByRole("checkbox", { name: libelleValeur(ST02.programme) }).check();
      await page.getByRole("checkbox", { name: ST07A.attendus.caseAdmission }).check();
      await verifierConformite(page);
      await page.getByRole("button", { name: "Enregistrer le déclencheur" }).click();
      await expect(page.getByRole("status").filter({ hasText: ST07A.attendus.enregistre })).toBeVisible();
      const installation = await installationFixe(request, ST07A.tenant, { ...ST07A.installation, unites: [] });
      const patient = await creerPatientAuNam(request, ST07A.tenant, { nom: nomUnique(ST07A.patient.nom), prenom: ST07A.patient.prenom,
        dateNaissance: ST07A.patient.dateNaissance, nam: valeurUnique(ST07A.patient.gabaritNam) });
      const cas = await declarerCas(request, ST07A.tenant, { patientId: patient, programmeId: workflow.programme, installationId: installation,
        debut: ST07A.debut });
      const [declare] = await casDeclaresDuPatient(request, ST07A.tenant, patient);

      // Act
      const decision = await deciderCas(request, ST07A.tenant, cas, { version: declare?.version, etatId: workflow.confirme,
        motifId: workflow.motif });

      // Assert
      expect(decision.status()).toBe(204);
      expect(await transmissionsDuCas(request, cas)).toEqual([expect.objectContaining({ statut: "EN_ATTENTE", destination: "SI_SPIN" })]);
      await page.reload();
      const premiere = page.getByRole("table", { name: ST07A.attendus.tableau }).getByRole("row").nth(1);
      await expect(premiere.getByRole("cell", { name: ST07A.attendus.statut })).toBeVisible();
      await expect(premiere.getByRole("cell", { name: ST07A.attendus.destination })).toBeVisible();
      await expect(premiere.getByRole("cell", { name: ST07A.attendus.nature })).toBeVisible();
      await expect(page.getByRole("checkbox", { name: ST07A.attendus.caseAdmission })).toBeChecked();
      await expect(page.getByLabel("État déclencheur")).toHaveValue(workflow.confirme);
      await verifierConformite(page);
    });
});
