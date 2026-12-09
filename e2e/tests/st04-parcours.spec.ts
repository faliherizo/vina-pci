// Annexe 7.00, critères prouvés ici : A.1.7, A.7.1 (matrice e2e/donnees/exigences-fonctionnelles.json).
import { expect, test, type APIRequestContext } from "../src/session";
import {
  catalogueFixe, creerConnecteur, creerInstallation, creerPatientAuNam, creerUnite, envoyerHl7, leverPrecaution, nomUnique,
  patientDuDossier, precautionsDuPatient, valeurDuCatalogue, valeurUnique,
} from "../src/api";
import { verifierConformite } from "../src/conformite";
import { messageHl7, ST04, type GabaritHl7 } from "../src/donnees";

/** Installation, unités et connecteur ADT propres au test ; renvoie le code du connecteur. */
async function installationAvecConnecteur(request: APIRequestContext, gabarit: { readonly gabaritCode: string; readonly nom: string }) {
  const code = valeurUnique(gabarit.gabaritCode);
  const installation = await creerInstallation(request, ST04.tenant, code, gabarit.nom);
  await creerUnite(request, ST04.tenant, installation, ST04.unites.urgence);
  await creerUnite(request, ST04.tenant, installation, ST04.unites.medecine);
  const connecteur = valeurUnique(ST04.connecteur.gabaritCode);
  await creerConnecteur(request, ST04.tenant, { code: connecteur, nom: ST04.connecteur.nom, systemeSource: ST04.connecteur.systemeSource,
    installationId: installation, typeDossier: ST04.connecteur.typeDossier, typeProvincial: ST04.connecteur.typeProvincial });
  return { code, installation, connecteur };
}

/** Catalogues fixes des précautions (communs à toutes les largeurs : la désignation est la même pour tous les tirs). */
async function cataloguesFixes(request: APIRequestContext) {
  const { tenant, catalogues, valeurs } = ST04;
  const types = await catalogueFixe(request, tenant, catalogues.types.code, catalogues.types.libelle);
  const motifs = await catalogueFixe(request, tenant, catalogues.motifs.code, catalogues.motifs.libelle);
  const levees = await catalogueFixe(request, tenant, catalogues.motifsLevee.code, catalogues.motifsLevee.libelle);
  await valeurDuCatalogue({ api: request, tenant, catalogue: types }, valeurs.type);
  await valeurDuCatalogue({ api: request, tenant, catalogue: motifs }, valeurs.motif);
  const negativation = await valeurDuCatalogue({ api: request, tenant, catalogue: levees }, valeurs.motifLevee);
  return { negativation };
}

test.describe("ST-04 — parcours régional et précautions", () => {
  test("la fiche montre les séjours de deux installations, le transfert annulé gardé dans l'historique (CA-1, CA-3)",
    async ({ page, request }) => {
      // Arrange
      const hull = await installationAvecConnecteur(request, ST04.installations.hull);
      const gatineau = await installationAvecConnecteur(request, ST04.installations.gatineau);
      const champs = { dossier: valeurUnique(ST04.patient.gabaritDossier), nam: valeurUnique(ST04.patient.gabaritNam),
        nom: nomUnique(ST04.patient.nom), prenom: ST04.patient.prenom, naissance: ST04.patient.naissance };
      const visiteHull = valeurUnique(ST04.visite.gabaritNumero);
      const envoyer = (connecteur: string, gabarit: GabaritHl7, autres: Readonly<Record<string, string>>) =>
        envoyerHl7(request, ST04.tenant, connecteur, messageHl7(gabarit, { ...champs, controle: valeurUnique("ST04-######"), ...autres }));
      const { moments, unites } = ST04;
      await envoyer(hull.connecteur, ST04.admission, { visite: visiteHull, unite: unites.urgence.code, moment: moments.admissionHull });
      await envoyer(hull.connecteur, ST04.transfert, { visite: visiteHull, unite: unites.medecine.code, moment: moments.transfert });
      await envoyer(hull.connecteur, ST04.annulationTransfert, { visite: visiteHull, moment: moments.annulation });
      await envoyer(hull.connecteur, ST04.sortie, { visite: visiteHull, moment: moments.sortieHull });
      const admission = await envoyer(gatineau.connecteur, ST04.admission, { visite: valeurUnique(ST04.visite.gabaritNumero),
        unite: unites.urgence.code, moment: moments.admissionGatineau });
      expect(await admission.json()).toMatchObject({ statut: ST04.attendus.traite });
      const patient = await patientDuDossier(request, ST04.tenant, champs.dossier);

      // Act
      await page.goto(`/patients/${patient ?? ""}`);

      // Assert
      const sejourHull = page.getByRole("article", { name: `${hull.code} — ${ST04.installations.hull.nom} · visite ${visiteHull}` });
      await expect(sejourHull).toBeVisible();
      await expect(sejourHull.getByRole("listitem")).toHaveCount(3);
      await expect(sejourHull.getByText(/annulé le/)).toBeVisible();
      await expect(page.getByRole("article", { name: new RegExp(`^${gatineau.code} — `) })).toBeVisible();
      await verifierConformite(page);
    });

  test("les catalogues désignés dans l'interface servent à déclarer puis lever une précaution (CA-2, CA-6, CA-7)",
    async ({ page, request }) => {
      // Parcours le plus long de la suite (préparation par l'API, deux modales, quatre contrôles axe-core) : délai triplé.
      test.slow();

      // Arrange
      const { negativation } = await cataloguesFixes(request);
      const installation = await installationAvecConnecteur(request, ST04.installations.hull);
      const patient = await creerPatientAuNam(request, ST04.tenant, { nom: nomUnique(ST04.patient.nom), prenom: ST04.patient.prenom,
        dateNaissance: "1979-06-15", nam: valeurUnique(ST04.patient.gabaritNam) });
      const { catalogues, valeurs } = ST04;
      await page.goto("/administration/precautions");
      await page.getByRole("button", { name: "Modifier les paramètres" }).click();
      const parametres = page.getByRole("dialog");
      await parametres.getByLabel("Catalogue des types de précaution").selectOption({ label: `${catalogues.types.code} — ${catalogues.types.libelle}` });
      await parametres.getByLabel("Catalogue des motifs", { exact: true }).selectOption({ label: `${catalogues.motifs.code} — ${catalogues.motifs.libelle}` });
      await parametres.getByLabel("Catalogue des motifs de levée").selectOption({
        label: `${catalogues.motifsLevee.code} — ${catalogues.motifsLevee.libelle}` });
      await verifierConformite(page);
      await parametres.getByRole("button", { name: "Enregistrer les paramètres" }).click();
      await expect(page.getByRole("dialog")).toBeHidden();
      await page.goto(`/patients/${patient}`);
      await page.getByRole("button", { name: "Déclarer une précaution" }).click();
      const declaration = page.getByRole("dialog");
      await declaration.getByLabel("Installation").selectOption({ label: `${installation.code} — ${ST04.installations.hull.nom}` });
      await declaration.getByLabel("Type de précaution").selectOption({ label: `${valeurs.type.code} — ${valeurs.type.libelle}` });
      await declaration.getByLabel("Motif", { exact: true }).selectOption({ label: `${valeurs.motif.code} — ${valeurs.motif.libelle}` });
      await declaration.getByLabel("Début").fill(ST04.precaution.debut);
      await verifierConformite(page);
      await declaration.getByRole("button", { name: "Enregistrer la précaution" }).click();
      const libelle = `${valeurs.type.code} — ${valeurs.type.libelle}`;
      await page.getByRole("button", { name: `Lever ${libelle}` }).click();
      const levee = page.getByRole("dialog");
      await levee.getByLabel("Fin").fill(ST04.precaution.fin);
      await levee.getByRole("button", { name: "Lever la précaution" }).click();
      await expect(levee.getByText(ST04.attendus.motifLeveeRequis)).toBeVisible();
      await verifierConformite(page);
      await levee.getByLabel("Motif de levée").selectOption({ label: `${valeurs.motifLevee.code} — ${valeurs.motifLevee.libelle}` });

      // Act
      await levee.getByRole("button", { name: "Lever la précaution" }).click();

      // Assert
      await expect(page.getByRole("cell", { name: new RegExp(`Levée le .*${valeurs.motifLevee.code}`) })).toBeVisible();
      const [precaution] = await precautionsDuPatient(request, ST04.tenant, patient);
      const seconde = await leverPrecaution(request, ST04.tenant, { patient, precaution: precaution?.id ?? "" },
        { fin: `${ST04.precaution.fin}:00`, motifLevee: negativation });
      expect(seconde.status()).toBe(422);
      expect(await seconde.json()).toMatchObject({ code: ST04.attendus.dejaLevee });
      await verifierConformite(page);
    });
});
