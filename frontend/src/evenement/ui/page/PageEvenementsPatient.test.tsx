import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import type { FormulaireSaisie } from "../../domaine/modele/Evenement";
import { violations } from "../../../test/accessibilite";
import { EvenementMemoire } from "../../../test/EvenementMemoire";
import { PatientMemoire } from "../../../test/PatientMemoire";
import { rendreRoute } from "../../../test/rendu";

const champ = { longueurMaximale: null, minimum: null, maximum: null, options: [] };
const ISO: FormulaireSaisie = { id: "f-iso", code: "iso", libelles: { "fr-CA": "Infection de site opératoire" }, version: 2, champs: [
  { ...champ, code: "site", libelles: { "fr-CA": "Site" }, type: "LISTE", estObligatoire: true,
    options: [{ id: "v-profond", code: "PROFOND", libelles: { "fr-CA": "Profond" } }] },
  { ...champ, code: "delai", libelles: { "fr-CA": "Délai" }, type: "NOMBRE", estObligatoire: false, minimum: 0, maximum: 90 },
  { ...champ, code: "date", libelles: { "fr-CA": "Date" }, type: "DATE", estObligatoire: false },
  { ...champ, code: "compte", libelles: { "fr-CA": "Compte" }, type: "NOMBRE", estObligatoire: false },
  { ...champ, code: "reprise", libelles: { "fr-CA": "Reprise" }, type: "BOOLEEN", estObligatoire: false }] };

function memoire(): EvenementMemoire {
  const evenement = new EvenementMemoire();
  evenement.formulaires = [ISO];
  evenement.installations = [{ id: "i-hull", code: "HULL", nom: "Hôpital de Hull" }];
  return evenement;
}

const PATIENTS = () => new PatientMemoire([{ id: "p-1", nom: "Tremblay", prenom: "Jeanne", dateNaissance: "1985-04-12", etatIdentite: "PROVISOIRE" as const, identifiants: [], sexeId: null }]);

async function ouvrir(evenement: EvenementMemoire) {
  const utilisateur = userEvent.setup();
  const rendu = rendreRoute("/patients/p-1", { evenement, patients: PATIENTS() });
  const section = await screen.findByRole("region", { name: "Événements" });
  await utilisateur.click(await within(section).findByRole("button", { name: "Saisir un événement" }));
  const modale = screen.getByRole("dialog");
  await utilisateur.selectOptions(within(modale).getByLabelText("Formulaire"), "f-iso");
  return { utilisateur, modale, rendu };
}

describe("PageEvenementsPatient", () => {
  it("saisit un événement selon les champs typés du formulaire publié (CA-1)", async () => {
    // Arrange
    const evenement = memoire();
    const { utilisateur, modale, rendu } = await ouvrir(evenement);
    await utilisateur.selectOptions(within(modale).getByLabelText("Installation"), "i-hull");
    await utilisateur.type(within(modale).getByLabelText("Moment"), "2026-11-10T08:00");
    await utilisateur.selectOptions(within(modale).getByLabelText("Site (obligatoire)"), "v-profond");
    await utilisateur.type(within(modale).getByLabelText("Délai"), "5");
    await utilisateur.selectOptions(within(modale).getByLabelText("Reprise"), "true");
    expect(within(modale).getByText("Nombre de — à —.")).toBeInTheDocument();
    expect(await violations(rendu.container)).toEqual([]);

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer l'événement" }));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Événements du patient, du plus récent au plus ancien" });
    expect(within(tableau).getByText("Infection de site opératoire (version 2)")).toBeInTheDocument();
    expect(within(tableau).getByText(/Délai : 5 · Reprise : Oui/)).toBeInTheDocument();
  });

  it("signale le champ obligatoire manquant (CA-2)", async () => {
    // Arrange
    const { utilisateur, modale } = await ouvrir(memoire());

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer l'événement" }));

    // Assert
    expect(await within(modale).findByText("Ce champ est obligatoire.")).toBeInTheDocument();
  });

  it("annonce un patient sans événement", async () => {
    // Act
    rendreRoute("/patients/p-1", { evenement: memoire(), patients: PATIENTS() });

    // Assert
    expect(await screen.findByText("Aucun événement pour ce patient.")).toBeInTheDocument();
  });

  it("signale l'échec de lecture des événements", async () => {
    // Arrange
    const panne = memoire();
    panne.listerEvenements = () => Promise.reject(new Error("panne"));

    // Act
    rendreRoute("/patients/p-1", { evenement: panne, patients: PATIENTS() });

    // Assert
    expect(await within(await screen.findByRole("region", { name: "Événements" })).findByRole("alert")).toBeInTheDocument();
  });

  it("affiche une valeur négative et un formulaire disparu", async () => {
    // Arrange
    const evenement = memoire();
    evenement.evenements = [{ id: "e1", formulaire: ISO, version: 2, installationId: "i", moment: "2026-11-09T07:30:00", declarePar: "pci-2",
      valeurs: { reprise: "false", site: "v-profond" }, valeursDeListe: { "v-profond": { id: "v-profond", code: "PROFOND", libelles: { "fr-CA": "Profond" } } } },
    { id: "e2", formulaire: null, version: 1, installationId: "i", moment: "2026-11-01T07:30:00", declarePar: "pci-2", valeurs: {}, valeursDeListe: {} }];

    // Act
    rendreRoute("/patients/p-1", { evenement, patients: PATIENTS() });

    // Assert
    expect(await screen.findByText("Site : PROFOND — Profond · Reprise : Non")).toBeInTheDocument();
    expect(screen.getByText("— (version 1)")).toBeInTheDocument();
  });

  it("enregistre un événement sans formulaire choisi tel que la doublure l'accepte", async () => {
    // Arrange
    const evenement = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/patients/p-1", { evenement, patients: PATIENTS() });
    const section = await screen.findByRole("region", { name: "Événements" });
    await utilisateur.click(await within(section).findByRole("button", { name: "Saisir un événement" }));
    const modale = screen.getByRole("dialog");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer l'événement" }));

    // Assert
    expect(await screen.findByText("— (version 1)")).toBeInTheDocument();
  });
});
