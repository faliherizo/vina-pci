import { screen, within } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { ConfigurationMemoire } from "../../../test/ConfigurationMemoire";
import { rendreRoute } from "../../../test/rendu";

describe("menus et tableau de bord adaptés au rôle (MT-06 a)", () => {
  it("ne montre à une microbiologiste ni les éclosions ni leurs indicateurs (CA-1)", async () => {
    // Arrange
    const configuration = new ConfigurationMemoire();
    configuration.permissions = ["surveillance.lire", "laboratoire.lire"];
    configuration.retenus = ["ECLOSIONS_OUVERTES", "CAS_SUIVIS"];
    configuration.lireSession = () => Promise.resolve({ sujet: "micro", permissions: configuration.permissions, indicateurs: ["CAS_SUIVIS"] });

    // Act
    rendreRoute("/", { configuration });

    // Assert
    const navigation = screen.getByRole("navigation", { name: "Navigation principale" });
    expect(await within(navigation).findByRole("link", { name: "Laboratoire", hidden: true })).toBeInTheDocument();
    expect(within(navigation).queryByRole("link", { name: "Registre des éclosions", hidden: true })).not.toBeInTheDocument();
    expect(within(navigation).queryByRole("button", { name: "Éclosions" })).not.toBeInTheDocument();
    const indicateurs = screen.getByRole("list", { name: "Indicateurs de la portée" });
    expect(await within(indicateurs).findAllByRole("listitem")).toHaveLength(1);
  });

  it("ne propose que les liens sans permission (tableau de bord, aide, billets de soutien, mon espace) tant que la session est indisponible", async () => {
    // Arrange
    const configuration = new ConfigurationMemoire();
    configuration.lireSession = () => Promise.reject(new Error("panne"));

    // Act
    rendreRoute("/", { configuration });

    // Assert
    const navigation = screen.getByRole("navigation", { name: "Navigation principale" });
    expect(await within(navigation).findByRole("link", { name: "Tableau de bord", hidden: true })).toBeInTheDocument();
    expect(within(navigation).getAllByRole("link", { hidden: true }).map((lien) => lien.textContent)).toEqual(["Tableau de bord", "Aide", "Mes billets de soutien",
      "Mon espace"]);
  });
});
