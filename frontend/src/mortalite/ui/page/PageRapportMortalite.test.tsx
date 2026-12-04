import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import type { RapportMortalite } from "../../domaine/modele/Mortalite";
import { violations } from "../../../test/accessibilite";
import { MortaliteMemoire, ORIGINE_SAISIE, RAPPORT_MORTALITE_VIDE } from "../../../test/MortaliteMemoire";
import { rendreRoute } from "../../../test/rendu";

const DECES = { id: "d-1", patientId: "p-1", installationId: "i-hull", date: "2026-10-20", cause: "Choc septique", imputabilite: "ATTRIBUABLE",
  declarePar: "moi", declareLe: "2026-10-21T08:00:00Z", origine: ORIGINE_SAISIE };
const RAPPORT: RapportMortalite = { totaux: { deces: 21, associes: 4, attribuables: 2 }, page: 1, totalPages: 2, elements: [
  { deces: DECES, estAssocie: true, portages: [{ agentId: "a-sarm", debut: "2026-09-01" }],
    diagnostics: [{ casId: "c-1", programmeId: "g-bact", debut: "2026-10-05", estNosocomial: true },
      { casId: "c-2", programmeId: "g-inconnu", debut: "2026-10-10", estNosocomial: false }] },
  { deces: { ...DECES, id: "d-2", patientId: "p-2", installationId: "i-autre", imputabilite: "NON_LIEE", date: "2026-10-12", cause: null,
    origine: { ...ORIGINE_SAISIE, date: "INTERFACE", cause: null } }, estAssocie: false,
    portages: [], diagnostics: [] }] };

function memoire(rapport: RapportMortalite = RAPPORT): MortaliteMemoire {
  const mortalite = new MortaliteMemoire();
  mortalite.installations = [{ id: "i-hull", code: "HULL", nom: "Hôpital de Hull" }];
  mortalite.agents = [{ id: "a-sarm", code: "SARM", libelles: { "fr-CA": "Staphylocoque doré résistant" } }];
  mortalite.programmes = [{ id: "g-bact", code: "BACT", libelles: { "fr-CA": "Bactériémie" } }];
  mortalite.rapport = rapport;
  return mortalite;
}

async function afficher(mortalite: MortaliteMemoire, periode: readonly [string, string], installation = "") {
  const utilisateur = userEvent.setup();
  const rendu = rendreRoute("/analytique/mortalite", { mortalite });
  await screen.findByRole("option", { name: "HULL — Hôpital de Hull" });
  if (installation !== "") await utilisateur.selectOptions(screen.getByLabelText("Installation"), installation);
  if (periode[0] !== "") await utilisateur.type(screen.getByLabelText("Début"), periode[0]);
  if (periode[1] !== "") await utilisateur.type(screen.getByLabelText("Fin"), periode[1]);
  await utilisateur.click(screen.getByRole("button", { name: "Afficher le rapport" }));
  return { rendu, utilisateur };
}

describe("PageRapportMortalite (ST-22, A.4.6, A.4.8, UI-71)", () => {
  it("montre les totaux et, par décès, la cause, le portage et le diagnostic, sans nom de patient ni violation", async () => {
    // Arrange
    const mortalite = memoire();

    // Act
    const { rendu } = await afficher(mortalite, ["2026-10-01", "2026-10-31"], "i-hull");

    // Assert
    const totaux = await screen.findByLabelText("Totaux de la période");
    expect(totaux).toHaveTextContent(/Décès\s*21/);
    expect(screen.getByLabelText("Totaux de la période")).toHaveTextContent(/Associés à une infection nosocomiale\s*4/);
    expect(screen.getByLabelText("Totaux de la période")).toHaveTextContent(/Attribuables\s*2/);
    const tableau = screen.getByRole("table", { name: "Décès de la période" });
    const premiere = within(tableau).getByRole("row", { name: /^2026-10-20/ });
    const seconde = within(tableau).getByRole("row", { name: /^2026-10-12/ });
    expect(premiere).toHaveTextContent("HULL — Hôpital de Hull");
    expect(premiere).toHaveTextContent("Choc septique");
    expect(premiere).toHaveTextContent("Attribuable à l'infection");
    expect(premiere).toHaveTextContent("SARM — Staphylocoque doré résistant (depuis le 2026-09-01)");
    expect(premiere).toHaveTextContent("BACT — Bactériémie — début le 2026-10-05 · nosocomial");
    expect(premiere).toHaveTextContent("g-inconnu — début le 2026-10-10");
    expect(seconde).toHaveTextContent("i-autre");
    expect(seconde).toHaveTextContent("Non liée à l'infection");
    expect(seconde).toHaveTextContent("2026-10-12 · reçu de l'ADT");
    expect(seconde).toHaveTextContent("À compléter");
    expect(premiere).not.toHaveTextContent("reçu de l'ADT");
    expect(within(seconde).getAllByText("Aucun")).toHaveLength(2);
    expect(within(tableau).getAllByRole("link").map((lien) => lien.getAttribute("href"))).toEqual(["/patients/p-1", "/patients/p-2"]);
    expect(within(tableau).getByRole("link", { name: "Voir la fiche — décès du 2026-10-20" })).toBeInTheDocument();
    expect(tableau).not.toHaveTextContent("Tremblay");
    expect(mortalite.demandesRapport.at(-1)).toEqual({ debut: "2026-10-01", fin: "2026-10-31", installationId: "i-hull", page: 1 });
    expect(await violations(rendu.container)).toEqual([]);
  });

  it("demande toutes les installations de la portée par défaut", async () => {
    // Arrange
    const mortalite = memoire();

    // Act
    await afficher(mortalite, ["2026-10-01", "2026-10-31"]);

    // Assert
    expect(await screen.findByRole("table", { name: "Décès de la période" })).toBeInTheDocument();
    expect(mortalite.demandesRapport.at(-1)?.installationId).toBe("");
  });

  it("demande la page suivante au serveur", async () => {
    // Arrange
    const mortalite = memoire();
    const { utilisateur } = await afficher(mortalite, ["2026-10-01", "2026-10-31"]);
    await screen.findByRole("table", { name: "Décès de la période" });

    // Act
    await utilisateur.click(screen.getByRole("button", { name: /suivante/i }));

    // Assert
    expect(mortalite.demandesRapport.at(-1)?.page).toBe(2);
  });

  it("annonce une période sans décès, sans tableau", async () => {
    // Act
    await afficher(memoire(RAPPORT_MORTALITE_VIDE), ["2026-10-01", "2026-10-31"]);

    // Assert
    expect(await screen.findByText("Aucun décès dans la période.")).toBeInTheDocument();
    expect(screen.queryByRole("table")).not.toBeInTheDocument();
  });

  it("signale une période inversée sur le champ fin (CA-5), sans violation", async () => {
    // Act
    const { rendu } = await afficher(memoire(), ["2026-10-31", "2026-10-01"]);

    // Assert
    expect(await screen.findByText("La fin de la période doit suivre son début.")).toBeInTheDocument();
    expect(screen.getByLabelText("Fin")).toHaveAttribute("aria-invalid", "true");
    expect(screen.queryByRole("table")).not.toBeInTheDocument();
    expect(await violations(rendu.container)).toEqual([]);
  });

  it("explique une installation introuvable", async () => {
    // Arrange
    const mortalite = memoire();
    vi.spyOn(mortalite, "rapporter").mockRejectedValue(new ErreurApi(404, "mortalite.installation-introuvable"));

    // Act
    await afficher(mortalite, ["2026-10-01", "2026-10-31"]);

    // Assert
    expect(await screen.findByRole("alert")).toHaveTextContent("Installation introuvable ou hors de votre portée.");
  });

  it("laisse les identifiants quand les catalogues ne sont pas lisibles", async () => {
    // Arrange
    const mortalite = memoire();
    vi.spyOn(mortalite, "listerAgents").mockRejectedValue(new ErreurApi(403, "commun.securite.acces-refuse"));
    vi.spyOn(mortalite, "listerProgrammes").mockRejectedValue(new ErreurApi(403, "commun.securite.acces-refuse"));

    // Act
    await afficher(mortalite, ["2026-10-01", "2026-10-31"]);

    // Assert
    const tableau = await screen.findByRole("table", { name: "Décès de la période" });
    expect(tableau).toHaveTextContent("a-sarm (depuis le 2026-09-01)");
    expect(tableau).toHaveTextContent("g-bact — début le 2026-10-05");
  });

  it("signale l'échec de lecture des installations", async () => {
    // Arrange
    const mortalite = memoire();
    vi.spyOn(mortalite, "listerInstallations").mockRejectedValue(new Error("indisponible"));

    // Act
    rendreRoute("/analytique/mortalite", { mortalite });

    // Assert
    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });
});
