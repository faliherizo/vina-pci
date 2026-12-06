import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { fiche, memoire } from "../../../test/EclosionDonnees";
import { rendreRoute } from "../../../test/rendu";
import type { CasRattache, DetailEclosion } from "../../domaine/modele/Eclosion";

function cas(rang: number, debut: string | null): CasRattache {
  return { casId: `k-${String(rang)}`, patientId: debut === null ? null : "p-1", installationId: debut === null ? null : "i-hull", debut,
    justification: `Lien ${String(rang)}`, rattachePar: "moi", rattacheLe: "2026-03-05T10:00:00Z" };
}

const SUIVIE: DetailEclosion = { ...fiche("e-1", "ECL-1"), mesures: ["m-iso", "m-inconnue"],
  eclosion: { ...fiche("e-1", "ECL-1").eclosion, agentId: "a-noro", nombreCas: 2 },
  cas: [cas(1, "2026-03-02"), cas(2, null)], courbe: [{ jour: "2026-03-02", nombre: 1 }, { jour: "2026-03-03", nombre: 0 }] };

describe("PageEclosion", () => {
  it("présente le résumé, la ligne du temps, la courbe et les cas, sans nom", async () => {
    // Act
    const { container } = rendreRoute("/eclosions/e-1", { eclosion: memoire(SUIVIE) });

    // Assert
    expect(await screen.findByRole("heading", { name: "Éclosion ECL-1" })).toBeInTheDocument();
    expect(screen.getByText("ISOLEMENT — ISOLEMENT, m-inconnue")).toBeInTheDocument();
    const ligne = screen.getByRole("list", { name: "Ligne du temps" });
    expect(within(ligne).getAllByRole("listitem").map((jalon) => jalon.textContent)).toEqual(["2026-03-01 — Début de l'éclosion",
      "2026-03-02 — Début d'un cas rattaché (Lien 1)", "2026-03-05 — Début d'un cas rattaché (Lien 2)"]);
    const courbe = screen.getByRole("table", { name: "Cas par date de début" });
    expect(within(courbe).getAllByRole("row")).toHaveLength(3);
    const tableau = screen.getByRole("table", { name: "Cas rattachés" });
    expect(within(tableau).getByRole("link", { name: "Fiche du patient" })).toHaveAttribute("href", "/patients/p-1");
    expect(within(tableau).getByRole("cell", { name: "Non disponible" })).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("présente l'origine d'une éclosion reprise du système maison (ST-50)", async () => {
    // Arrange
    const reprise: DetailEclosion = { ...fiche("e-1", "SPI-001"), reprisDe: "SPI" };

    // Act
    const { container } = rendreRoute("/eclosions/e-1", { eclosion: memoire(reprise) });

    // Assert
    expect(await screen.findByText("Reprise de SPI")).toBeInTheDocument();
    expect(screen.getByText("Origine")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("ne présente aucune origine pour une éclosion ouverte dans la plateforme", async () => {
    // Act
    rendreRoute("/eclosions/e-1", { eclosion: memoire(SUIVIE) });

    // Assert
    expect(await screen.findByRole("heading", { name: "Éclosion ECL-1" })).toBeInTheDocument();
    expect(screen.queryByText("Origine")).not.toBeInTheDocument();
  });

  it("pagine les cas rattachés au-delà de dix", async () => {
    // Arrange
    const nombreuse = { ...SUIVIE, cas: Array.from({ length: 12 }, (_, rang) => cas(rang, "2026-03-02")) };
    const utilisateur = userEvent.setup();
    rendreRoute("/eclosions/e-1", { eclosion: memoire(nombreuse) });
    const tableau = await screen.findByRole("table", { name: "Cas rattachés" });

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Page suivante" }));

    // Assert
    expect(within(tableau).getAllByRole("row")).toHaveLength(3);
    expect(within(tableau).getByRole("cell", { name: "Lien 11" })).toBeInTheDocument();
  });

  it("rattache un cas candidat paginé avec sa justification", async () => {
    // Arrange
    const eclosion = memoire(fiche("e-1", "ECL-1"));
    eclosion.candidats = Array.from({ length: 11 }, (_, rang) => ({ id: `c-${String(rang)}`, programmeId: "g-gastro",
      installationId: rang === 10 ? null : "i-hull", debut: "2026-03-04" }));
    const utilisateur = userEvent.setup();
    rendreRoute("/eclosions/e-1", { eclosion });
    await utilisateur.click(await screen.findByRole("button", { name: "Rattacher un cas" }));
    const modale = await screen.findByRole("dialog", { name: "Rattacher un cas" });
    await utilisateur.click(within(modale).getByRole("button", { name: "Page suivante" }));
    await utilisateur.selectOptions(await within(modale).findByLabelText("Cas de surveillance"), "c-10");
    await utilisateur.type(within(modale).getByLabelText("Justification"), "Même unité");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Rattacher le cas" }));

    // Assert
    expect(await screen.findByRole("cell", { name: "Même unité" })).toBeInTheDocument();
    expect(eclosion.fiches[0]?.cas[0]?.casId).toBe("c-10");
  });

  it("exige la justification du rattachement", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/eclosions/e-1", { eclosion: memoire(fiche("e-1", "ECL-1")) });
    await utilisateur.click(await screen.findByRole("button", { name: "Rattacher un cas" }));
    const modale = await screen.findByRole("dialog", { name: "Rattacher un cas" });

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Rattacher le cas" }));

    // Assert
    expect(await within(modale).findByText("Justifiez le rattachement.")).toBeInTheDocument();
  });

  it("ajuste les installations et les mesures", async () => {
    // Arrange
    const eclosion = memoire(fiche("e-1", "ECL-1"));
    const utilisateur = userEvent.setup();
    rendreRoute("/eclosions/e-1", { eclosion });
    await utilisateur.click(await screen.findByRole("button", { name: "Ajuster les installations et les mesures" }));
    const modale = await screen.findByRole("dialog", { name: "Ajuster les installations et les mesures" });
    await utilisateur.click(within(modale).getByRole("checkbox", { name: "GAT — Gatineau" }));
    await utilisateur.click(within(modale).getByRole("checkbox", { name: "ISOLEMENT — ISOLEMENT" }));

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer" }));

    // Assert
    await waitFor(() => expect(eclosion.fiches[0]?.eclosion.lieux).toEqual(["i-hull", "i-gat"]));
    expect(eclosion.fiches[0]?.mesures).toEqual(["m-iso"]);
  });

  it("signale une installation manquante sur le groupe de cases", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/eclosions/e-1", { eclosion: memoire(fiche("e-1", "ECL-1")) });
    await utilisateur.click(await screen.findByRole("button", { name: "Ajuster les installations et les mesures" }));
    const modale = await screen.findByRole("dialog", { name: "Ajuster les installations et les mesures" });
    await utilisateur.click(within(modale).getByRole("checkbox", { name: "HULL — Hôpital de Hull" }));

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer" }));

    // Assert
    expect(await within(modale).findByText("Choisissez au moins une installation touchée.")).toBeInTheDocument();
    expect(await violations(modale)).toEqual([]);
  });

  it("refuse une clôture antérieure au dernier cas, puis clôture", async () => {
    // Arrange
    const eclosion = memoire({ ...fiche("e-1", "ECL-1"), cas: [cas(1, "2026-03-10")] });
    const utilisateur = userEvent.setup();
    rendreRoute("/eclosions/e-1", { eclosion });
    await utilisateur.click(await screen.findByRole("button", { name: "Clôturer l'éclosion" }));
    const modale = await screen.findByRole("dialog", { name: "Clôturer l'éclosion ECL-1" });
    await utilisateur.type(within(modale).getByLabelText("Date de fin"), "2026-03-05");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Clôturer" }));

    // Assert
    expect(await within(modale).findByText("La date de fin ne peut pas précéder le début du dernier cas rattaché.")).toBeInTheDocument();
    await utilisateur.clear(within(modale).getByLabelText("Date de fin"));
    await utilisateur.type(within(modale).getByLabelText("Date de fin"), "2026-03-11");
    await utilisateur.click(within(modale).getByRole("button", { name: "Clôturer" }));
    expect(await screen.findByText("Du 2026-03-01 au 2026-03-11")).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "Rattacher un cas" })).not.toBeInTheDocument();
  });

  it("signale une éclosion introuvable et une courbe vide", async () => {
    // Act
    const premier = rendreRoute("/eclosions/e-x", { eclosion: memoire() });

    // Assert
    expect(await within(premier.container).findByText("Éclosion introuvable.")).toBeInTheDocument();
    premier.unmount();
    rendreRoute("/eclosions/e-1", { eclosion: memoire(fiche("e-1", "ECL-1")) });
    expect(await screen.findByText("Aucun cas rattaché : la courbe est vide.")).toBeInTheDocument();
    expect(screen.getByText("Aucun cas rattaché.")).toBeInTheDocument();
  });

  it("exclut les cas déjà rattachés, signale l'échec de lecture des cas et se ferme", async () => {
    // Arrange
    const eclosion = memoire({ ...fiche("e-1", "ECL-1"), cas: [cas(1, "2026-03-02")] });
    eclosion.candidats = [{ id: "k-1", programmeId: "g-gastro", installationId: "i-hull", debut: "2026-03-02" }];
    const enPanne = memoire(fiche("e-1", "ECL-1"));
    enPanne.listerCas = () => Promise.reject(new Error("panne"));
    const utilisateur = userEvent.setup();
    const premier = rendreRoute("/eclosions/e-1", { eclosion });
    await utilisateur.click(await screen.findByRole("button", { name: "Rattacher un cas" }));
    const modale = await screen.findByRole("dialog", { name: "Rattacher un cas" });
    await within(modale).findByText("Page 1 sur 1");
    expect(within(modale).getAllByRole("option")).toHaveLength(1);

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Fermer" }));

    // Assert
    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    premier.unmount();
    rendreRoute("/eclosions/e-1", { eclosion: enPanne });
    await utilisateur.click(await screen.findByRole("button", { name: "Rattacher un cas" }));
    expect(await within(await screen.findByRole("dialog")).findByRole("alert")).toBeInTheDocument();
  });
});
