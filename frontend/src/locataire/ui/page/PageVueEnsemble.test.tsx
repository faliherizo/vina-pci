import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { PlateformeMemoire } from "../../../test/PlateformeMemoire";
import { rendreRoute, sessionPlateforme } from "../../../test/rendu";

const ATTENTE = { timeout: 5000 };

function memoire(): PlateformeMemoire {
  const plateforme = new PlateformeMemoire();
  plateforme.locataires = [
    { id: "t-1", code: "cisss-a", nom: "CISSS A", languesActives: ["fr-CA"], fuseauHoraire: "America/Toronto", administrateurInitial: "admin",
      statut: "ACTIF", motifSuspension: null },
    { id: "t-2", code: "cisss-b", nom: "CISSS B", languesActives: ["fr-CA"], fuseauHoraire: "America/Toronto", administrateurInitial: "admin",
      statut: "SUSPENDU", motifSuspension: "Contrat échu" },
  ];
  plateforme.inactifs.set("t-2", ["alerte"]);
  return plateforme;
}

describe("PageVueEnsemble (ST-65, CA-4, UI-93)", () => {
  it("présente les tenants par statut, les modules au catalogue et l'adoption de chacun", async () => {
    // Act
    const { container } = rendreRoute("/plateforme", { session: sessionPlateforme(), plateforme: memoire() });

    // Assert
    const indicateurs = await screen.findByRole("list", { name: "Indicateurs de la plateforme" }, ATTENTE);
    expect(await within(indicateurs).findByText("Tenants inscrits")).toBeInTheDocument();
    const adoption = await screen.findByRole("table", { name: "Adoption de chaque module par les tenants" }, ATTENTE);
    expect(within(adoption).getByRole("row", { name: /Porteurs de BMR et alertes 1 sur 2 tenants/ })).toBeInTheDocument();
    expect(within(adoption).getByRole("row", { name: /Utilisateurs et rôles 2 sur 2 tenants Socle, toujours actif/ })).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("chiffre les tenants inscrits, actifs et suspendus", async () => {
    // Act
    rendreRoute("/plateforme", { session: sessionPlateforme(), plateforme: memoire() });

    // Assert
    await screen.findByRole("table", { name: "Adoption de chaque module par les tenants" }, ATTENTE);
    const indicateurs = screen.getByRole("list", { name: "Indicateurs de la plateforme" });
    expect(within(indicateurs).getByText("Tenants inscrits").closest("li")).toHaveTextContent("2");
    expect(within(indicateurs).getByText("Tenants actifs").closest("li")).toHaveTextContent("1");
    expect(within(indicateurs).getByText("Tenants suspendus").closest("li")).toHaveTextContent("1");
    expect(within(indicateurs).getByText("Modules au catalogue").closest("li")).toHaveTextContent("3");
  });

  it("mène d'un module de l'adoption à sa gestion", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme", { session: sessionPlateforme(), plateforme: memoire() });
    const adoption = await screen.findByRole("table", { name: "Adoption de chaque module par les tenants" }, ATTENTE);

    // Act
    await utilisateur.click(within(adoption).getByRole("link", { name: "Porteurs de BMR et alertes" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 2, name: "Porteurs de BMR et alertes" }, ATTENTE)).toBeInTheDocument();
  });

  it("annonce un refus de lecture et rend les indicateurs indisponibles", async () => {
    // Arrange
    const plateforme = memoire();
    plateforme.estSyntheseRefusee = true;

    // Act
    rendreRoute("/plateforme", { session: sessionPlateforme(), plateforme });

    // Assert
    expect(await screen.findByRole("alert", {}, ATTENTE)).toBeInTheDocument();
    expect(screen.queryByRole("table", { name: "Adoption de chaque module par les tenants" })).not.toBeInTheDocument();
  });
});
