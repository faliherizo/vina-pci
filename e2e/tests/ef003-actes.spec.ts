import { expect, test, type APIRequestContext } from "../src/session";
import {
  catalogueFixe, designerCatalogueExpositions, envoyerHl7, installationFixe, nomUnique, patientDuDossier, valeurFixe, valeurUnique,
} from "../src/api";
import { libelleValeur } from "../src/aides";
import { verifierConformite } from "../src/conformite";
import { EF003_ACTES, messageHl7, ST03BIS } from "../src/donnees";
import { hl7 } from "../src/surveillance";

type Source = (typeof EF003_ACTES.sources)[number];

const JOUR_MS = 24 * 3600 * 1000;

/** Catalogue des types d'exposition désigné, type de l'acte traduit depuis le système de la source, connecteur fixe de la source. */
async function preparerSource(request: APIRequestContext, source: Source): Promise<void> {
  const { tenant } = EF003_ACTES;
  const catalogue = await catalogueFixe(request, tenant, ST03BIS.catalogue.code, ST03BIS.catalogue.libelle);
  await valeurFixe({ api: request, tenant, catalogue }, source.type, source.connecteur.systemeSource);
  await designerCatalogueExpositions(request, tenant, catalogue);
  await installationFixe(request, tenant, { ...EF003_ACTES.installation, unites: [EF003_ACTES.unite], connecteur: {
    ...source.connecteur, typeDossier: EF003_ACTES.typeDossier } });
}

/** Patient fictif admis par le connecteur de la source ; rend les champs HL7 de son séjour et son identifiant. */
async function admettre(request: APIRequestContext, source: Source): Promise<{ champs: Record<string, string>; patient: string }> {
  const champs = { systeme: source.connecteur.systemeSource, dossier: valeurUnique(EF003_ACTES.patient.gabaritDossier),
    nom: nomUnique(EF003_ACTES.patient.nom), prenom: EF003_ACTES.patient.prenom, naissance: EF003_ACTES.patient.naissance,
    visite: valeurUnique(EF003_ACTES.visite.gabaritNumero), unite: EF003_ACTES.unite.code,
    admission: hl7(new Date(Date.now() - EF003_ACTES.joursDepuisAdmission * JOUR_MS)),
    acte: hl7(new Date(Date.now() - EF003_ACTES.joursDepuisActe * JOUR_MS)) };
  await envoyerHl7(request, EF003_ACTES.tenant, source.connecteur.code, messageHl7(EF003_ACTES.admission, { ...champs,
    controle: valeurUnique("A01-######") }));
  const patient = await patientDuDossier(request, EF003_ACTES.tenant, champs.dossier);
  if (patient === undefined) throw new Error("Patient admis introuvable par son dossier");
  return { champs, patient };
}

/** Acte BAR^P12 de ce code reçu par le connecteur de la source (comme le déposerait l'engin d'interface). */
function recevoirActe(request: APIRequestContext, source: Source, champs: Record<string, string>, code: string) {
  return envoyerHl7(request, EF003_ACTES.tenant, source.connecteur.code, messageHl7(EF003_ACTES.actes, { ...champs, code,
    controle: valeurUnique("P12-######") }));
}

/**
 * EF-003, EF-012 (ST-46) — infections associées aux procédures : les interventions (GIC) et les séances d'hémodialyse (Renal insight)
 * arrivent par interface et deviennent des expositions de la fiche, sans double saisie ; scénarios : e2e/scenarios/exigences-st62.md.
 */
test.describe("EF-003 — actes reçus par interface (BAR^P12)", () => {
  for (const source of EF003_ACTES.sources) {
    test(`un acte du ${source.cas} devient une exposition « ${EF003_ACTES.attendus.provenance} » de la fiche`, async ({ page, request }) => {
      // Arrange
      await preparerSource(request, source);
      const { champs, patient } = await admettre(request, source);

      // Act
      const reponse = await recevoirActe(request, source, champs, source.type.codeSource);

      // Assert
      expect(await reponse.json()).toMatchObject({ statut: EF003_ACTES.attendus.traite });
      await page.goto(`/patients/${patient}`);
      const ligne = page.getByRole("region", { name: EF003_ACTES.attendus.section }).getByRole("row")
        .filter({ hasText: libelleValeur(source.type) });
      await expect(ligne.getByRole("cell", { name: EF003_ACTES.attendus.provenance, exact: true })).toBeVisible();
      await verifierConformite(page);
    });
  }

  test("le même acte reçu de nouveau reste sans effet : une seule exposition", async ({ page, request }) => {
    // Arrange
    const [source] = EF003_ACTES.sources as [Source];
    await preparerSource(request, source);
    const { champs, patient } = await admettre(request, source);
    await recevoirActe(request, source, champs, source.type.codeSource);

    // Act
    const reponse = await recevoirActe(request, source, champs, source.type.codeSource);

    // Assert
    expect(await reponse.json()).toMatchObject({ statut: EF003_ACTES.attendus.sansEffet });
    await page.goto(`/patients/${patient}`);
    await expect(page.getByRole("region", { name: EF003_ACTES.attendus.section }).getByRole("row")
      .filter({ hasText: libelleValeur(source.type) })).toHaveCount(1);
  });

  test("un acte sans correspondance du tenant ne crée aucune exposition", async ({ page, request }) => {
    // Arrange
    const [source] = EF003_ACTES.sources as [Source];
    await preparerSource(request, source);
    const { champs, patient } = await admettre(request, source);

    // Act
    const reponse = await recevoirActe(request, source, champs, EF003_ACTES.codeSansCorrespondance);

    // Assert
    expect(await reponse.json()).toMatchObject({ statut: EF003_ACTES.attendus.sansEffet });
    await page.goto(`/patients/${patient}`);
    await expect(page.getByRole("region", { name: EF003_ACTES.attendus.section }).getByText(EF003_ACTES.attendus.aucune)).toBeVisible();
  });
});
