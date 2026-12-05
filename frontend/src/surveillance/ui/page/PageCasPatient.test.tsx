import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { PatientMemoire } from "../../../test/PatientMemoire";
import { rendreRoute } from "../../../test/rendu";
import { SurveillanceMemoire } from "../../../test/SurveillanceMemoire";
import type { Cas, ParametresSurveillance } from "../../domaine/modele/Surveillance";

const PATIENT = { id: "p-1", nom: "Tremblay", prenom: "Jeanne", dateNaissance: "1985-04-12", etatIdentite: "PROVISOIRE" as const,
  identifiants: [], sexeId: null };
const valeur = (id: string, code: string, estEnVigueur = true) => ({ id, code, libelles: { "fr-CA": code }, estEnVigueur });
const PARAMETRES: ParametresSurveillance = { catalogueProgrammesId: "k-p", catalogues: [], organismes: [], specimens: [],
  programmes: [valeur("g-gastro", "GASTRO"), valeur("g-vieux", "VIEUX", false)], etats: [valeur("e-av", "A-VALIDER")], motifs: [],
  workflow: { catalogueEtatsId: "k-e", catalogueMotifsId: null, etatInitialId: "e-av", transitions: [] } };
const DECLARE: Cas = { id: "c-1", patientId: "p-1", programmeId: "g-gastro", installationId: "i-hull", debut: "2026-03-01",
  signaleLe: "2026-03-02T13:00:00Z", origine: { nature: "declaration", auteur: "moi" }, etatId: null, version: 0, acquisition: "INDETERMINEE" };

function memoire(...cas: Cas[]): SurveillanceMemoire {
  const surveillance = new SurveillanceMemoire(PARAMETRES);
  surveillance.cas = cas;
  surveillance.installations = [{ id: "i-hull", code: "HULL", nom: "Hôpital de Hull" },
    { id: "i-gat", code: "GAT", nom: "Hôpital de Gatineau" }];
  return surveillance;
}

function rendre(surveillance: SurveillanceMemoire) {
  return rendreRoute("/patients/p-1", { patients: new PatientMemoire([PATIENT]), surveillance });
}

describe("PageCasPatient", () => {
  it("liste les cas du patient et ne propose la correction que des cas déclarés sans décision", async () => {
    // Act
    const { container } = rendre(memoire(DECLARE, { ...DECLARE, id: "c-2", etatId: "e-av", debut: "2026-02-01" },
      { ...DECLARE, id: "c-3", patientId: "p-2" }));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Cas de surveillance" });
    expect(within(tableau).getAllByRole("row")).toHaveLength(3);
    expect(within(tableau).getAllByRole("button", { name: /Corriger le cas/ })).toHaveLength(1);
    expect(within(tableau).queryByRole("link", { name: "Fiche du patient" })).not.toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("indique l'absence de cas", async () => {
    // Act
    rendre(memoire());

    // Assert
    expect(await screen.findByText("Aucun cas pour ce patient.")).toBeInTheDocument();
  });

  it("déclare un cas avec les seuls programmes en vigueur", async () => {
    // Arrange
    const surveillance = memoire();
    const utilisateur = userEvent.setup();
    const { container } = rendre(surveillance);
    await utilisateur.click(await screen.findByRole("button", { name: "Déclarer un cas" }));
    const modale = screen.getByRole("dialog");
    expect(within(modale).queryByRole("option", { name: "VIEUX — VIEUX" })).not.toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
    await utilisateur.selectOptions(within(modale).getByLabelText("Programme"), "g-gastro");
    await utilisateur.selectOptions(within(modale).getByLabelText("Installation"), "i-gat");
    await utilisateur.type(within(modale).getByLabelText("Date de début"), "2026-03-05");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer le cas" }));

    // Assert
    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(surveillance.cas).toEqual([expect.objectContaining({ patientId: "p-1", programmeId: "g-gastro", installationId: "i-gat",
      debut: "2026-03-05" })]);
  });

  it("affiche le refus de chaque champ manquant", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendre(memoire());
    await utilisateur.click(await screen.findByRole("button", { name: "Déclarer un cas" }));
    const modale = screen.getByRole("dialog");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer le cas" }));

    // Assert
    expect(await within(modale).findByText("Choisissez un programme.")).toBeInTheDocument();
    expect(within(modale).getByText("Choisissez une installation.")).toBeInTheDocument();
    expect(within(modale).getByText("Indiquez la date de début.")).toBeInTheDocument();
  });

  it("corrige l'installation d'un cas déclaré, préremplie à l'ouverture", async () => {
    // Arrange
    const surveillance = memoire(DECLARE);
    const utilisateur = userEvent.setup();
    rendre(surveillance);
    await utilisateur.click(await screen.findByRole("button", { name: "Corriger le cas GASTRO — GASTRO du 2026-03-01" }));
    const modale = screen.getByRole("dialog");
    expect(within(modale).getByLabelText("Date de début")).toHaveValue("2026-03-01");
    await utilisateur.selectOptions(within(modale).getByLabelText("Installation"), "i-gat");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer le cas" }));

    // Assert
    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(surveillance.cas[0]).toMatchObject({ installationId: "i-gat", version: 1 });
  });

  it("laisse l'installation à choisir quand le cas n'en porte pas", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendre(memoire({ ...DECLARE, installationId: null }));

    // Act
    await utilisateur.click(await screen.findByRole("button", { name: /Corriger le cas/ }));

    // Assert
    expect(within(screen.getByRole("dialog")).getByLabelText("Installation")).toHaveValue("");
  });

  it("signale une correction refusée", async () => {
    // Arrange
    const surveillance = memoire(DECLARE);
    surveillance.corrigerCas = () => Promise.reject(new Error("refus"));
    const utilisateur = userEvent.setup();
    rendre(surveillance);
    await utilisateur.click(await screen.findByRole("button", { name: /Corriger le cas/ }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Enregistrer le cas" }));

    // Assert
    expect(await within(screen.getByRole("dialog")).findByRole("alert")).toBeInTheDocument();
  });

  it("signale l'échec du chargement des cas et des paramètres", async () => {
    // Arrange
    const sansCas = memoire();
    sansCas.listerCas = () => Promise.reject(new Error("panne"));
    const sansParametres = memoire();
    sansParametres.lireParametres = () => Promise.reject(new Error("panne"));

    // Act
    const premier = rendre(sansCas);

    // Assert
    expect(await within(premier.container).findByRole("alert")).toBeInTheDocument();
    premier.unmount();
    rendre(sansParametres);
    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });
});

describe("PageCasPatient — vue consolidée (ST-38 b)", () => {
  it("mentionne le dossier d'origine d'un cas venu d'un dossier absorbé et ne propose pas sa correction", async () => {
    // Arrange
    const surveillance = memoire(DECLARE, { ...DECLARE, id: "c-2", patientId: "p-2" });
    surveillance.dossiersReunis = { "p-1": ["p-2"] };

    // Act
    const { container } = rendre(surveillance);

    // Assert
    const tableau = await screen.findByRole("table", { name: "Cas de surveillance" });
    expect(within(tableau).getByRole("link", { name: "Ouvrir le dossier d'origine P-2" })).toHaveAttribute("href", "/patients/p-2");
    expect(within(tableau).getAllByRole("button", { name: /Corriger le cas/ })).toHaveLength(1);
    expect(within(tableau).getByText("Se modifie depuis le dossier d'origine")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });
});
