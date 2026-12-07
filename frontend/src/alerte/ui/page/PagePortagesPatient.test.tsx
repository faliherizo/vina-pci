import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { AlerteMemoire } from "../../../test/AlerteMemoire";
import { PatientMemoire } from "../../../test/PatientMemoire";
import { rendreRoute } from "../../../test/rendu";
import type { ParametresAlerte, Portage } from "../../domaine/modele/Alerte";

const PATIENT = { id: "p-1", nom: "Tremblay", prenom: "Jeanne", dateNaissance: "1985-04-12", etatIdentite: "PROVISOIRE" as const,
  identifiants: [], sexeId: null };
const valeur = (id: string, code: string, estEnVigueur = true) => ({ id, code, libelles: { "fr-CA": code }, estEnVigueur });
const PARAMETRES: ParametresAlerte = { catalogueAgentsId: "k-a", catalogueMotifsFinId: "k-m", catalogues: [],
  agents: [valeur("g-epc", "EPC"), valeur("g-vieux", "VIEUX", false)], motifsFin: [valeur("m-neg", "NEGATIVATION")] };
const ACTIF: Portage = { id: "po-1", patientId: "p-1", agentId: "g-epc", debut: "2026-10-01", casId: null, declarePar: "conseillere-1", levee: null,
  origine: null };

function memoire(...portages: Portage[]): AlerteMemoire {
  const alerte = new AlerteMemoire(PARAMETRES);
  alerte.portages = portages;
  return alerte;
}

function rendre(alerte: AlerteMemoire) {
  return rendreRoute("/patients/p-1", { patients: new PatientMemoire([PATIENT]), alerte });
}

describe("PagePortagesPatient", () => {
  it("liste les portages et ne propose la levée que des actifs", async () => {
    // Act
    const { container } = rendre(memoire(ACTIF, { ...ACTIF, id: "po-2", levee: { fin: "2026-10-20", motifFinId: "m-neg" } }));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Statut porteur" });
    expect(within(tableau).getAllByRole("button", { name: "Lever le portage EPC — EPC" })).toHaveLength(1);
    expect(within(tableau).getByText("Levé le 2026-10-20 (NEGATIVATION — NEGATIVATION)")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("montre sous un portage repris ses notes et son prélèvement d'origine (ST-54, CA-3)", async () => {
    // Act
    const { container } = rendre(memoire({ ...ACTIF, origine: { notes: "Porteur connu", prelevementLe: "2025-03-10", resultat: "POSITIF" } }));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Statut porteur" });
    expect(within(tableau).getByText("Origine (système maison)")).toBeInTheDocument();
    expect(within(tableau).getByText("Porteur connu")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("indique l'absence de portage", async () => {
    // Act
    rendre(memoire());

    // Assert
    expect(await screen.findByText("Aucun portage pour ce patient.")).toBeInTheDocument();
  });

  it("déclare un portage avec les seuls agents en vigueur", async () => {
    // Arrange
    const alerte = memoire();
    const utilisateur = userEvent.setup();
    const { container } = rendre(alerte);
    await utilisateur.click(await screen.findByRole("button", { name: "Déclarer un portage" }));
    const modale = screen.getByRole("dialog");
    expect(within(modale).queryByRole("option", { name: "VIEUX — VIEUX" })).not.toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
    await utilisateur.selectOptions(within(modale).getByLabelText("Agent"), "g-epc");
    await utilisateur.type(within(modale).getByLabelText("Date de début"), "2026-10-01");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer le portage" }));

    // Assert
    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(alerte.portages).toEqual([expect.objectContaining({ agentId: "g-epc", debut: "2026-10-01" })]);
  });

  it("affiche le refus de chaque champ manquant", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendre(memoire());
    await utilisateur.click(await screen.findByRole("button", { name: "Déclarer un portage" }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Enregistrer le portage" }));

    // Assert
    expect(await screen.findByText("Choisissez l'agent.")).toBeInTheDocument();
    expect(screen.getByText("Indiquez la date de début.")).toBeInTheDocument();
  });

  it("lève un portage avec un motif de fin", async () => {
    // Arrange
    const alerte = memoire(ACTIF);
    const utilisateur = userEvent.setup();
    rendre(alerte);
    await utilisateur.click(await screen.findByRole("button", { name: "Lever le portage EPC — EPC" }));
    const modale = screen.getByRole("dialog");
    await utilisateur.type(within(modale).getByLabelText("Date de fin"), "2026-10-20");
    await utilisateur.selectOptions(within(modale).getByLabelText("Motif de fin"), "m-neg");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Lever le portage" }));

    // Assert
    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(alerte.portages[0]?.levee).toEqual({ fin: "2026-10-20", motifFinId: "m-neg" });
  });

  it("signale une levée refusée", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendre(memoire(ACTIF));
    await utilisateur.click(await screen.findByRole("button", { name: "Lever le portage EPC — EPC" }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Lever le portage" }));

    // Assert
    expect(await screen.findByText("Choisissez le motif de fin.")).toBeInTheDocument();
  });

  it("signale l'échec du chargement des portages et des paramètres", async () => {
    // Arrange
    const sansPortages = memoire();
    sansPortages.listerPortages = () => Promise.reject(new Error("panne"));
    const sansParametres = memoire();
    sansParametres.lireParametres = () => Promise.reject(new Error("panne"));

    // Act
    const premier = rendre(sansPortages);

    // Assert
    expect(await within(premier.container).findByRole("alert")).toBeInTheDocument();
    premier.unmount();
    rendre(sansParametres);
    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });
});

describe("PagePortagesPatient — vue consolidée (ST-38 b)", () => {
  it("mentionne le dossier d'origine d'un portage venu d'un dossier absorbé et ne propose pas sa levée", async () => {
    // Act
    const { container } = rendre(memoire(ACTIF, { ...ACTIF, id: "po-2", patientId: "p-2" }));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Statut porteur" });
    expect(within(tableau).getByRole("link", { name: "Ouvrir le dossier d'origine P-2" })).toHaveAttribute("href", "/patients/p-2");
    expect(within(tableau).getAllByRole("button", { name: "Lever le portage EPC — EPC" })).toHaveLength(1);
    expect(within(tableau).getByText("Se modifie depuis le dossier d'origine")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });
});
