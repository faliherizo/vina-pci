import { expect, test, type APIRequestContext } from "../src/session";
import { envoyerHl7, installationFixe, nomUnique, sejoursDuDossier, valeurUnique } from "../src/api";
import { suffixeProjet } from "../src/aides";
import { filtrerListe } from "../src/listes";
import { verifierConformite } from "../src/conformite";
import { EF012_CONSOLIDE as JEU, messageHl7 } from "../src/donnees";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.7.5, B.7.14

type Nature = keyof typeof JEU.connecteur.prefixes;

/** Les deux installations fixes, chacune avec l'unité reçue ; rend leurs identifiants. */
async function installations(request: APIRequestContext): Promise<{ readonly emettrice: string; readonly designee: string }> {
  const emettrice = await installationFixe(request, JEU.tenant, { ...JEU.installations.emettrice, unites: [JEU.unite] });
  const designee = await installationFixe(request, JEU.tenant, { ...JEU.installations.designee, unites: [JEU.unite] });
  return { emettrice, designee };
}

/** Connecteur fixe du projet, consolidé ou simple, rattaché à l'installation émettrice (créé au premier tir) ; rend son code. */
async function connecteurDuProjet(request: APIRequestContext, nature: Nature, projet: string): Promise<string> {
  const code = `${JEU.connecteur.prefixes[nature]}${suffixeProjet(projet)}`;
  await installationFixe(request, JEU.tenant, { ...JEU.installations.emettrice, unites: [JEU.unite], connecteur: { code,
    nom: JEU.connecteur.nom, systemeSource: JEU.connecteur.systemeSource, typeDossier: JEU.connecteur.typeDossier,
    installationParMessage: nature === "consolide" } });
  return code;
}

/** Admission d'un patient fictif désignant cet établissement en PV1-3.4 ; rend la réponse et le dossier. */
async function admettre(request: APIRequestContext, code: string, etablissement: string) {
  const dossier = valeurUnique(JEU.patient.gabaritDossier);
  const reponse = await envoyerHl7(request, JEU.tenant, code, messageHl7(JEU.admission, { dossier, etablissement,
    controle: valeurUnique("A01-######"), nom: nomUnique(JEU.patient.nom), prenom: JEU.patient.prenom, naissance: JEU.patient.naissance,
    visite: valeurUnique(JEU.visite.gabaritNumero), unite: JEU.unite.code }));
  return { reponse, dossier };
}

/**
 * EF-012 (ST-30, addenda 02 réponse 22) — un même connecteur reçoit les admissions de plusieurs installations (flux consolidé sous
 * eClinibase) ; scénarios : e2e/scenarios/exigences-st62.md.
 */
test.describe("EF-012 — flux d'admission consolidé", () => {
  test("la case « flux consolidé » cochée dans la modale est enregistrée avec le connecteur (CA-4)", async ({ page, request }) => {
    // Arrange
    await installations(request);
    const code = valeurUnique(JEU.connecteur.gabaritCode);
    await page.goto("/administration/integration");
    await page.getByRole("button", { name: "Nouveau connecteur" }).click();
    const modale = page.getByRole("dialog");
    await modale.getByLabel("Code", { exact: true }).fill(code);
    await modale.getByLabel("Nom", { exact: true }).fill(JEU.connecteur.nom);
    await modale.getByLabel("Système source", { exact: true }).fill(JEU.connecteur.systemeSource);
    await modale.getByLabel("Installation émettrice").selectOption({ label: `${JEU.installations.emettrice.code} — ${JEU.installations.emettrice.nom}` });
    await modale.getByLabel("Type d'identifiant du dossier (MR)").selectOption(JEU.connecteur.typeDossier);
    await modale.getByRole("checkbox", { name: JEU.attendus.caseConsolidee }).check();
    await verifierConformite(page);

    // Act
    await modale.getByRole("button", { name: "Enregistrer le connecteur" }).click();

    // Assert
    await filtrerListe(page, code);
    const ligne = page.getByRole("row").filter({ has: page.getByRole("cell", { name: `${code} — ${JEU.connecteur.nom}` }) });
    await expect(ligne.getByRole("cell", { name: JEU.attendus.systemeConsolide, exact: true })).toBeVisible();
    await verifierConformite(page);
  });

  test("le connecteur consolidé ouvre le séjour dans l'installation reçue en PV1-3.4 (CA-1)", async ({ request }, infos) => {
    // Arrange
    const { designee } = await installations(request);
    const code = await connecteurDuProjet(request, "consolide", infos.project.name);

    // Act
    const { reponse, dossier } = await admettre(request, code, JEU.installations.designee.code);

    // Assert
    expect(await reponse.json()).toMatchObject({ statut: JEU.attendus.traite });
    expect(await sejoursDuDossier(request, JEU.tenant, dossier)).toEqual([expect.objectContaining({ installationId: designee })]);
  });

  test("un établissement inconnu met le message en exception, sans séjour (CA-2)", async ({ page, request }, infos) => {
    // Arrange
    await installations(request);
    const code = await connecteurDuProjet(request, "consolide", infos.project.name);

    // Act
    const { reponse, dossier } = await admettre(request, code, JEU.etablissementInconnu);

    // Assert
    expect(await reponse.json()).toMatchObject({ statut: JEU.attendus.exception });
    expect(await sejoursDuDossier(request, JEU.tenant, dossier)).toEqual([]);
    await page.goto("/administration/integration");
    const ligne = page.getByRole("row").filter({ has: page.getByRole("cell", { name: code, exact: true }) }).first();
    await expect(ligne.getByRole("cell", { name: JEU.attendus.motifInconnu })).toBeVisible();
    await verifierConformite(page);
  });

  test("sans l'option, l'établissement reçu est ignoré : le séjour reste à l'installation du connecteur (CA-3)", async ({ request }, infos) => {
    // Arrange
    const { emettrice } = await installations(request);
    const code = await connecteurDuProjet(request, "simple", infos.project.name);

    // Act
    const { reponse, dossier } = await admettre(request, code, JEU.installations.designee.code);

    // Assert
    expect(await reponse.json()).toMatchObject({ statut: JEU.attendus.traite });
    expect(await sejoursDuDossier(request, JEU.tenant, dossier)).toEqual([expect.objectContaining({ installationId: emettrice })]);
  });
});
