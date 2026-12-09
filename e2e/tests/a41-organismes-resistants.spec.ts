import { expect, test, type APIRequestContext, type Page } from "../src/session";
import {
  ADRESSE_API, casDeclaresDuPatient, catalogueFixe, creerIndicateur, declarerCas, deciderCas, designerProgrammes, envoyerHl7,
  installationFixe, jeton, nomUnique, patientDuDossier, valeurDuCatalogue, valeurUnique,
} from "../src/api";
import { joursAvant, suffixeProjet } from "../src/aides";
import { verifierConformite } from "../src/conformite";
import { A41, messageHl7, ST03, ST04 } from "../src/donnees";
import { preparerWorkflow, type Workflow } from "../src/transmissions";

type Gabarit = (typeof A41.indicateurs)[keyof typeof A41.indicateurs];

interface Lieu { readonly id: string; readonly code: string; readonly connecteur: string }

/**
 * Installation fixe propre au projet et au test : le numérateur compte tous les cas du programme dans l'installation, et les tests
 * s'exécutent en parallèle. Étiquette de test courte : le code de connecteur est borné à 30 caractères.
 */
async function lieu(request: APIRequestContext, projet: string, test: string): Promise<Lieu> {
  const suffixe = `${suffixeProjet(projet)}-${test}`;
  const code = `${A41.installation.prefixeCode}${suffixe}`;
  const connecteur = `${A41.connecteur.prefixeCode}${suffixe}`;
  const id = await installationFixe(request, A41.tenant, { code, nom: A41.installation.nom, unites: [ST04.unites.urgence],
    connecteur: { code: connecteur, nom: ST04.connecteur.nom, systemeSource: ST04.connecteur.systemeSource,
      typeDossier: ST04.connecteur.typeDossier, typeProvincial: ST04.connecteur.typeProvincial } });
  return { id, code, connecteur };
}

/** Programme résistant (SARM du jeu A.5.1) dans le catalogue désigné des programmes ; rend son identifiant. */
async function programmeResistant(request: APIRequestContext): Promise<string> {
  const programmes = await catalogueFixe(request, A41.tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  const programme = await valeurDuCatalogue({ api: request, tenant: A41.tenant, catalogue: programmes }, A41.programme.programme);
  await designerProgrammes(request, A41.tenant, programmes);
  return programme;
}

interface CasDeclare { readonly cas: string; readonly patient: string }

/** Patient fictif admis par ADT dans l'installation, puis un cas du programme déclaré pendant son séjour ; rend le cas et le patient. */
async function patientPorteur(request: APIRequestContext, cible: { readonly lieu: Lieu; readonly programme: string }): Promise<CasDeclare> {
  const dossier = valeurUnique(ST04.patient.gabaritDossier);
  await envoyerHl7(request, A41.tenant, cible.lieu.connecteur, messageHl7(ST04.admission, { dossier, nam: valeurUnique(A41.patient.gabaritNam),
    nom: nomUnique(A41.patient.nom), prenom: A41.patient.prenom, naissance: A41.patient.dateNaissance.replaceAll("-", ""),
    visite: valeurUnique(ST04.visite.gabaritNumero), controle: valeurUnique("A41-######"), unite: ST04.unites.urgence.code,
    moment: `${joursAvant(A41.joursAvantAdmission).replaceAll("-", "")}0800` }));
  const patientId = await patientDuDossier(request, A41.tenant, dossier);
  if (patientId === undefined) throw new Error("Patient admis introuvable par son dossier");
  const cas = await declarerCas(request, A41.tenant, { patientId, programmeId: cible.programme, installationId: cible.lieu.id,
    debut: joursAvant(A41.joursAvantCas) });
  return { cas, patient: patientId };
}

/** Patients porteurs déclarés l'un après l'autre (l'ADT de chacun doit être intégré avant sa déclaration). */
async function patientsPorteurs(request: APIRequestContext, cible: { readonly lieu: Lieu; readonly programme: string }, nombre: number):
Promise<readonly CasDeclare[]> {
  const declares: CasDeclare[] = [];
  for (let rang = 0; rang < nombre; rang += 1) declares.push(await patientPorteur(request, cible));
  return declares;
}

/** Cas confirmés par une décision du workflow de ST-02, comme une seconde personne (ST-02, CA-4). */
async function confirmer(request: APIRequestContext, declares: readonly CasDeclare[], workflow: Workflow): Promise<void> {
  for (const { cas, patient } of declares) {
    const declare = (await casDeclaresDuPatient(request, A41.tenant, patient)).find((element) => element.id === cas);
    const decision = await deciderCas(request, A41.tenant, cas, { version: declare?.version, etatId: workflow.confirme,
      motifId: workflow.motif });
    expect(decision.status()).toBe(204);
  }
}

/** Indicateur unique rapporté aux patients-jours, sur les états retenus (aucun : tous) ; rend son code et son identifiant. */
async function indicateur(request: APIRequestContext, gabarit: Gabarit, cible: { readonly programme: string; readonly etats: readonly string[] }) {
  const code = valeurUnique(gabarit.gabaritCode);
  const id = await creerIndicateur(request, A41.tenant, { code, libelles: { "fr-CA": gabarit.libelle }, formule: {
    programmeId: cible.programme, etats: cible.etats, denominateur: "PATIENTS_JOURS", multiplicateur: gabarit.multiplicateur } });
  return { code, id };
}

/** Numérateur de l'indicateur sur l'installation et la période, lu par l'API avant le tir. */
async function numerateur(request: APIRequestContext, indicateurId: string, installationId: string): Promise<number> {
  const parametres = new URLSearchParams({ installationId, debut: joursAvant(A41.joursPeriode), fin: joursAvant(0) });
  const reponse = await request.get(`${ADRESSE_API}/api/v1/analytique/indicateurs/${indicateurId}/resultat?${parametres.toString()}`,
    { headers: { Authorization: `Bearer ${jeton(A41.tenant)}` } });
  expect(reponse.status()).toBe(200);
  return ((await reponse.json()) as { numerateur: number }).numerateur;
}

/** Formulaire « Taux d'un indicateur » de l'écran Rapports, rempli pour l'indicateur, l'installation et la période. */
async function demanderLeTaux(page: Page, cible: { readonly code: string; readonly libelle: string; readonly lieu: Lieu }) {
  await page.goto("/analytique/rapports");
  const formulaire = page.getByRole("form", { name: "Taux d'un indicateur" });
  await formulaire.getByLabel("Indicateur").selectOption({ label: `${cible.code} — ${cible.libelle}` });
  await formulaire.getByLabel("Installation", { exact: true }).selectOption({ label: `${cible.lieu.code} — ${A41.installation.nom}` });
  await formulaire.getByLabel("Premier jour").fill(joursAvant(A41.joursPeriode));
  await formulaire.getByLabel("Dernier jour").fill(joursAvant(0));
  return formulaire;
}

/**
 * A.4.1, A.4.4, A.4.9 — patients colonisés ou infectés par un organisme résistant comptés, avec le taux de la période ; restreint à
 * l'état confirmé, le taux ne compte que les infections confirmées ; scénarios : e2e/scenarios/exigences-a-completes.md.
 */
test.describe("A.4.1 / A.4.4 / A.4.9 — organismes résistants comptés et rapportés", () => {
  test("chaque patient porteur d'un organisme résistant est compté au numérateur, avec le taux de la période (A.4.1, A.4.4)",
    async ({ page, request }, infos) => {
      // Parcours long (installation, deux ADT, deux cas, calcul, contrôle axe-core) : délai triplé.
      test.slow();

      // Arrange
      const programme = await programmeResistant(request);
      const ici = await lieu(request, infos.project.name, "TOUS");
      const { code, id } = await indicateur(request, A41.indicateurs.porteurs, { programme, etats: [] });
      const avant = await numerateur(request, id, ici.id);
      await patientsPorteurs(request, { lieu: ici, programme }, A41.patientsDeclares);
      const formulaire = await demanderLeTaux(page, { code, libelle: A41.indicateurs.porteurs.libelle, lieu: ici });

      // Act
      await formulaire.getByRole("button", { name: "Calculer" }).click();

      // Assert
      const resultat = page.getByRole("region", { name: `${code} — ${A41.indicateurs.porteurs.libelle}` }).getByRole("definition");
      await expect(resultat.nth(1)).toHaveText(String(avant + A41.patientsDeclares));
      await expect(resultat.first()).toHaveText(A41.attendus.taux);
      await verifierConformite(page);
    });

  test("restreint à l'état confirmé, le taux ne compte que les infections confirmées (A.4.9)", async ({ page, request }, infos) => {
    // Parcours long (workflow, installation, deux ADT, deux cas, une décision, calcul, contrôle axe-core) : délai triplé.
    test.slow();

    // Arrange
    const workflow = await preparerWorkflow(request, A41.tenant);
    const programme = await programmeResistant(request);
    const ici = await lieu(request, infos.project.name, "CONF");
    const { code, id } = await indicateur(request, A41.indicateurs.confirmes, { programme, etats: [workflow.confirme] });
    const avant = await numerateur(request, id, ici.id);
    const declares = await patientsPorteurs(request, { lieu: ici, programme }, A41.patientsDeclares);
    await confirmer(request, declares.slice(0, A41.patientsConfirmes), workflow);
    const formulaire = await demanderLeTaux(page, { code, libelle: A41.indicateurs.confirmes.libelle, lieu: ici });

    // Act
    await formulaire.getByRole("button", { name: "Calculer" }).click();

    // Assert
    const resultat = page.getByRole("region", { name: `${code} — ${A41.indicateurs.confirmes.libelle}` }).getByRole("definition");
    await expect(resultat.nth(1)).toHaveText(String(avant + A41.patientsConfirmes));
    await verifierConformite(page);
  });
});

