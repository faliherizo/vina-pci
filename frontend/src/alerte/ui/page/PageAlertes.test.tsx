import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { AlerteMemoire } from "../../../test/AlerteMemoire";
import { rendreRoute } from "../../../test/rendu";
import type { Alerte, ParametresAlerte } from "../../domaine/modele/Alerte";

const PARAMETRES: ParametresAlerte = { catalogueAgentsId: "k-a", catalogueMotifsFinId: null, catalogues: [],
  agents: [{ id: "g-epc", code: "EPC", libelles: { "fr-CA": "EPC" }, estEnVigueur: true }], motifsFin: [] };
const ALERTE: Alerte = { id: "a-1", patientId: "p-1", agentId: "g-epc", installationId: "i-hull", nature: "TRANSFERT",
  moment: "2026-11-03T10:00:00", emiseLe: "2026-11-03T15:00:00Z", accuse: null };

function memoire(...alertes: Alerte[]): AlerteMemoire {
  const alerte = new AlerteMemoire(PARAMETRES);
  alerte.alertes = alertes;
  alerte.installations = [{ id: "i-hull", code: "HULL", nom: "Hôpital de Hull" }];
  return alerte;
}

describe("PageAlertes", () => {
  it("liste la file sans donnée nominative, avec un lien vers la fiche", async () => {
    // Act
    const { container } = rendreRoute("/alertes", { alerte: memoire(ALERTE, { ...ALERTE, id: "a-2", installationId: "i-autre",
      nature: "INCONNUE" }) });

    // Assert
    const tableau = await screen.findByRole("table", { name: "Alertes porteurs" });
    expect(within(tableau).getAllByRole("cell", { name: "EPC — EPC" })).toHaveLength(2);
    expect(within(tableau).getByRole("cell", { name: "HULL" })).toBeInTheDocument();
    expect(within(tableau).getByRole("cell", { name: "i-autre" })).toBeInTheDocument();
    expect(within(tableau).getByText(/^Transfert — /)).toBeInTheDocument();
    expect(within(tableau).getByText(/^INCONNUE — /)).toBeInTheDocument();
    expect(within(tableau).getAllByRole("link", { name: "Fiche du patient" })[0]).toHaveAttribute("href", "/patients/p-1");
    expect(await violations(container)).toEqual([]);
  });

  it("accuse une alerte qui quitte la file, visible dans l'historique", async () => {
    // Arrange
    const alerte = memoire(ALERTE);
    const utilisateur = userEvent.setup();
    rendreRoute("/alertes", { alerte });

    // Act
    await utilisateur.click(await screen.findByRole("button", { name: /^Accuser l'alerte EPC — EPC à HULL du / }));

    // Assert
    expect(await screen.findByText("Aucune alerte en attente.")).toBeInTheDocument();
    await utilisateur.click(screen.getByRole("checkbox", { name: "Afficher aussi les alertes accusées" }));
    expect(await screen.findByText(/^Accusée par moi le /)).toBeInTheDocument();
  });

  it("signale un accusé refusé", async () => {
    // Arrange
    const alerte = memoire(ALERTE);
    alerte.accuser = () => Promise.reject(new Error("refus"));
    const utilisateur = userEvent.setup();
    rendreRoute("/alertes", { alerte });

    // Act
    await utilisateur.click(await screen.findByRole("button", { name: /^Accuser l'alerte/ }));

    // Assert
    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });

  it("indique un historique vide", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/alertes", { alerte: memoire() });

    // Act
    await utilisateur.click(await screen.findByRole("checkbox", { name: "Afficher aussi les alertes accusées" }));

    // Assert
    expect(await screen.findByText("Aucune alerte.")).toBeInTheDocument();
  });

  it("signale l'échec de la file et des paramètres", async () => {
    // Arrange
    const sansFile = memoire();
    sansFile.listerAlertes = () => Promise.reject(new Error("panne"));
    const sansParametres = memoire();
    sansParametres.lireParametres = () => Promise.reject(new Error("panne"));

    // Act
    const premier = rendreRoute("/alertes", { alerte: sansFile });

    // Assert
    expect(await within(premier.container).findByRole("alert")).toBeInTheDocument();
    premier.unmount();
    rendreRoute("/alertes", { alerte: sansParametres });
    await waitFor(() => expect(screen.getByRole("alert")).toBeInTheDocument());
  });
});
