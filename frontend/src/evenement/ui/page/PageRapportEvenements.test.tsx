import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import type { FormulaireSaisie, RapportEvenements } from "../../domaine/modele/Evenement";
import { violations } from "../../../test/accessibilite";
import { EvenementMemoire } from "../../../test/EvenementMemoire";
import { rendreRoute } from "../../../test/rendu";

const CHAMP = { longueurMaximale: null, minimum: null, maximum: null, estObligatoire: false };
const DACD: FormulaireSaisie = { id: "f-dacd", code: "complication-dacd", libelles: { "fr-CA": "Complication DACD" }, version: 1, champs: [
  { ...CHAMP, code: "issue", libelles: { "fr-CA": "Issue" }, type: "LISTE",
    options: [{ id: "v-colectomie", code: "COLECTOMIE", libelles: { "fr-CA": "Colectomie" } }, { id: "v-deces", code: "DECES", libelles: { "fr-CA": "Décès" } }] },
  { ...CHAMP, code: "note", libelles: { "fr-CA": "Note" }, type: "TEXTE", options: [] }] };
const RAPPORT: RapportEvenements = { total: 3, page: 1, totalPages: 2,
  repartition: [{ valeur: "v-colectomie", nombre: 2 }, { valeur: null, nombre: 1 }],
  elements: [{ evenement: "ev-1", patientId: "p-1", installationId: "i-hull", moment: "2026-11-10T08:00:00", valeur: "v-colectomie" },
    { evenement: "ev-2", patientId: "p-2", installationId: "i-inconnue", moment: "2026-11-11T08:00:00", valeur: null }] };

function memoire(rapport: RapportEvenements = RAPPORT): EvenementMemoire {
  const evenement = new EvenementMemoire();
  evenement.formulaires = [DACD];
  evenement.installations = [{ id: "i-hull", code: "HULL", nom: "Hôpital de Hull" }];
  evenement.rapport = rapport;
  return evenement;
}

async function produire(evenement: EvenementMemoire, periode: readonly [string, string]) {
  const utilisateur = userEvent.setup();
  const rendu = rendreRoute("/analytique/evenements", { evenement });
  await screen.findByRole("option", { name: "Complication DACD" });
  await utilisateur.selectOptions(screen.getByLabelText("Formulaire"), "f-dacd");
  await utilisateur.selectOptions(screen.getByLabelText("Champ de répartition"), "issue");
  await utilisateur.selectOptions(await screen.findByLabelText("Installation"), await screen.findByRole("option", { name: "HULL — Hôpital de Hull" }));
  await utilisateur.type(screen.getByLabelText("Du"), periode[0]);
  await utilisateur.type(screen.getByLabelText("Au"), periode[1]);
  await utilisateur.click(screen.getByRole("button", { name: "Produire le rapport" }));
  return { rendu, utilisateur };
}

describe("PageRapportEvenements (ST-19, A.4.12, UI-69)", () => {
  it("répartit les événements par valeur du champ de liste et détaille sans nom de patient, sans violation", async () => {
    // Arrange
    const evenement = memoire();

    // Act
    const { rendu } = await produire(evenement, ["2026-11-01", "2026-11-30"]);

    // Assert
    expect(await screen.findByText("3 événements dans la période.")).toBeInTheDocument();
    const repartition = screen.getByRole("table", { name: "Répartition par valeur" });
    expect(within(repartition).getByRole("row", { name: /Colectomie/ })).toHaveTextContent(/COLECTOMIE — Colectomie\s*2/);
    expect(within(repartition).getByRole("row", { name: /Non renseigné/ })).toHaveTextContent("1");
    const detail = screen.getByRole("table", { name: "Détail des événements" });
    expect(within(detail).getAllByRole("link").map((lien) => lien.getAttribute("href"))).toEqual(["/patients/p-1", "/patients/p-2"]);
    expect(within(detail).getByText("HULL")).toBeInTheDocument();
    expect(within(detail).getByText("i-inconnue")).toBeInTheDocument();
    expect(evenement.demandesRapport.at(-1)).toEqual({ formulaireId: "f-dacd", champ: "issue", installationId: "i-hull", debut: "2026-11-01",
      fin: "2026-11-30", page: 1 });
    expect(await violations(rendu.container)).toEqual([]);
  });

  it("demande la page suivante du détail au serveur", async () => {
    // Arrange
    const evenement = memoire();
    const { utilisateur } = await produire(evenement, ["2026-11-01", "2026-11-30"]);
    await screen.findByRole("table", { name: "Détail des événements" });

    // Act
    await utilisateur.click(screen.getByRole("button", { name: /suivante/i }));

    // Assert
    expect(evenement.demandesRapport.at(-1)?.page).toBe(2);
  });

  it("annonce une période sans événement, sans tableau", async () => {
    // Act
    await produire(memoire({ total: 0, repartition: [], elements: [], page: 1, totalPages: 0 }), ["2026-11-01", "2026-11-30"]);

    // Assert
    expect(await screen.findByText("Aucun événement dans la période.")).toBeInTheDocument();
    expect(screen.queryByRole("table")).not.toBeInTheDocument();
  });

  it("explique une période refusée par le serveur", async () => {
    // Act
    await produire(memoire(), ["2026-11-30", "2026-11-01"]);

    // Assert
    expect(await screen.findByText("Indiquez une période de 366 jours au plus, le début avant la fin.")).toBeInTheDocument();
  });

  it("exige le formulaire, le champ et l'installation avant d'interroger le serveur", async () => {
    // Arrange
    const evenement = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/analytique/evenements", { evenement });
    await screen.findByRole("option", { name: "Complication DACD" });

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Produire le rapport" }));

    // Assert
    expect(screen.getByRole("alert")).toHaveTextContent("Choisissez le formulaire, le champ et l'installation.");
    expect(evenement.demandesRapport).toEqual([]);
  });

  it("signale l'échec de lecture des formulaires", async () => {
    // Arrange
    const evenement = memoire();
    vi.spyOn(evenement, "listerFormulaires").mockRejectedValue(new Error("indisponible"));

    // Act
    rendreRoute("/analytique/evenements", { evenement });

    // Assert
    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });
});
