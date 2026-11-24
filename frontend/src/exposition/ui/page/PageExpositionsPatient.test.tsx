import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { memoire } from "../../../test/ExpositionDonnees";
import { PatientMemoire } from "../../../test/PatientMemoire";
import { rendreRoute } from "../../../test/rendu";

const EN_PLACE = { id: "x-1", typeId: "x-vent", installationId: "i-hull", debut: "2026-03-10T09:00", fin: null, provenance: "SAISIE",
  declarePar: "moi", precisions: { chirurgienCode: null, chirurgienNom: null, typeChirurgie: null } };

const PATIENT = { id: "p-1", nom: "Tremblay", prenom: "Jeanne", dateNaissance: "1985-04-12", etatIdentite: "PROVISOIRE" as const,
  identifiants: [], sexeId: null };

function section() {
  return screen.findByRole("region", { name: "Expositions" });
}

describe("PageExpositionsPatient", () => {
  it("liste les expositions du patient, en place ou retirées", async () => {
    // Arrange
    const exposition = memoire();
    exposition.expositions = [EN_PLACE, { ...EN_PLACE, id: "x-2", typeId: "x-inconnu", installationId: "i-autre", fin: "2026-03-13T07:00",
      provenance: "INCONNUE", precisions: { chirurgienCode: "C9", chirurgienNom: null, typeChirurgie: null } },
      { ...EN_PLACE, id: "x-3", typeId: "x-ancien", provenance: "LOT", precisions: { chirurgienCode: null, chirurgienNom: null, typeChirurgie: "GENOU" } }];

    // Act
    const { container } = rendreRoute("/patients/p-1", { patients: new PatientMemoire([PATIENT]), exposition });

    // Assert
    const tableau = await within(await section()).findByRole("table", { name: "Expositions" });
    expect(within(tableau).getByRole("cell", { name: "VENTILATEUR — VENTILATEUR" })).toBeInTheDocument();
    expect(within(tableau).getByRole("cell", { name: "x-inconnu" })).toBeInTheDocument();
    expect(within(tableau).getByRole("cell", { name: "i-autre" })).toBeInTheDocument();
    expect(within(tableau).getByRole("cell", { name: "Saisie" })).toBeInTheDocument();
    expect(within(tableau).getAllByRole("button", { name: /^Retirer l'exposition/ })).toHaveLength(2);
    expect(within(tableau).getByRole("cell", { name: "(C9)" })).toBeInTheDocument();
    expect(within(tableau).getByRole("cell", { name: "GENOU" })).toBeInTheDocument();
    expect(within(tableau).getByRole("cell", { name: "—" })).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("déclare une exposition dans une modale", async () => {
    // Arrange
    const exposition = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/patients/p-1", { patients: new PatientMemoire([PATIENT]), exposition });
    await utilisateur.click(await within(await section()).findByRole("button", { name: "Déclarer une exposition" }));
    const modale = screen.getByRole("dialog", { name: "Déclarer une exposition" });
    expect(within(modale).queryByRole("option", { name: /RETIRE/ })).not.toBeInTheDocument();
    await utilisateur.selectOptions(within(modale).getByLabelText("Type d'exposition"), "x-vent");
    await utilisateur.selectOptions(within(modale).getByLabelText("Installation"), "i-hull");
    await utilisateur.type(within(modale).getByLabelText("Début"), "2026-03-10T09:00");
    await utilisateur.type(within(modale).getByLabelText("Code du chirurgien"), "C100");
    await utilisateur.type(within(modale).getByLabelText("Nom du chirurgien"), "Dre Roy");
    await utilisateur.type(within(modale).getByLabelText("Type de chirurgie (code)"), "HANCHE");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer l'exposition" }));

    // Assert
    expect(await within(await section()).findByRole("cell", { name: "VENTILATEUR — VENTILATEUR" })).toBeInTheDocument();
    expect(within(await section()).getByRole("cell", { name: "Dre Roy (C100) · HANCHE" })).toBeInTheDocument();
    expect(exposition.expositions[0]?.installationId).toBe("i-hull");
  });

  it("signale un type manquant sur son champ", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients/p-1", { patients: new PatientMemoire([PATIENT]), exposition: memoire() });
    await utilisateur.click(await within(await section()).findByRole("button", { name: "Déclarer une exposition" }));
    const modale = screen.getByRole("dialog", { name: "Déclarer une exposition" });

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer l'exposition" }));

    // Assert
    expect(await within(modale).findByText("Choisissez le type d'exposition.")).toBeInTheDocument();
  });

  it("retire une exposition, puis refuse un second retrait", async () => {
    // Arrange
    const exposition = memoire();
    exposition.expositions = [EN_PLACE];
    const utilisateur = userEvent.setup();
    rendreRoute("/patients/p-1", { patients: new PatientMemoire([PATIENT]), exposition });
    await utilisateur.click(await within(await section()).findByRole("button", { name: "Retirer l'exposition VENTILATEUR — VENTILATEUR" }));
    const modale = screen.getByRole("dialog", { name: "Retirer l'exposition VENTILATEUR — VENTILATEUR" });
    await utilisateur.type(within(modale).getByLabelText("Fin"), "2026-03-13T07:00");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Retirer" }));

    // Assert
    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(exposition.expositions[0]?.fin).toBe("2026-03-13T07:00");
    await expect(exposition.retirer("p-1", "x-1", "2026-03-14T07:00")).rejects.toMatchObject({ statut: 422 });
  });

  it("exige la fin du retrait et ferme les modales", async () => {
    // Arrange
    const exposition = memoire();
    exposition.expositions = [EN_PLACE];
    const utilisateur = userEvent.setup();
    rendreRoute("/patients/p-1", { patients: new PatientMemoire([PATIENT]), exposition });
    await utilisateur.click(await within(await section()).findByRole("button", { name: /^Retirer l'exposition/ }));
    const modale = screen.getByRole("dialog");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Retirer" }));

    // Assert
    expect(await within(modale).findByText("Indiquez la fin.")).toBeInTheDocument();
    await utilisateur.click(within(modale).getByRole("button", { name: "Fermer" }));
    await utilisateur.click(await within(await section()).findByRole("button", { name: "Déclarer une exposition" }));
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Fermer" }));
    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
  });

  it("indique l'absence d'exposition et signale les échecs de lecture", async () => {
    // Arrange
    const sansParametres = memoire();
    sansParametres.lireParametres = () => Promise.reject(new Error("panne"));
    const sansListe = memoire();
    sansListe.listerExpositions = () => Promise.reject(new Error("panne"));

    // Act
    const premier = rendreRoute("/patients/p-1", { patients: new PatientMemoire([PATIENT]), exposition: memoire() });

    // Assert
    expect(await within(premier.container).findByText("Aucune exposition pour ce patient.")).toBeInTheDocument();
    premier.unmount();
    const second = rendreRoute("/patients/p-1", { patients: new PatientMemoire([PATIENT]), exposition: sansParametres });
    expect(await within(await section()).findByRole("alert")).toBeInTheDocument();
    second.unmount();
    rendreRoute("/patients/p-1", { patients: new PatientMemoire([PATIENT]), exposition: sansListe });
    expect(await within(await section()).findByRole("alert")).toBeInTheDocument();
  });
});
