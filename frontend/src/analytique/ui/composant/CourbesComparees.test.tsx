import { screen, within } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import type { ComparaisonCourbes, InstallationAnalytique } from "../../domaine/modele/Analytique";
import { violations } from "../../../test/accessibilite";
import { rendreAvecTraductions } from "../../../test/rendu";
import { CourbesComparees } from "./CourbesComparees";

function installations(nombre: number): readonly InstallationAnalytique[] {
  return Array.from({ length: nombre }, (_, rang) => ({ id: `i-${String(rang)}`, code: `H${String(rang)}`, nom: `Hôpital ${String(rang)}` }));
}

function comparaison(liste: readonly InstallationAnalytique[]): ComparaisonCourbes {
  return {
    programmeId: "p-sarm", mode: "INSTALLATIONS", granularite: "SEMAINE",
    series: liste.map((installation, rang) => ({ installationId: installation.id, debut: "2026-03-01", fin: "2026-03-14",
      points: [{ debut: "2026-03-01", cas: rang }, { debut: "2026-03-08", cas: rang + 1 }] })),
  };
}

describe("CourbesComparees", () => {
  it("superpose jusqu'à six courbes avec leur légende (ST-35)", () => {
    // Arrange
    const liste = installations(6);

    // Act
    const { container } = rendreAvecTraductions(<CourbesComparees comparaison={comparaison(liste)} installations={liste} />);

    // Assert
    expect(screen.getByText("Légende des courbes")).toBeInTheDocument();
    expect(container.querySelectorAll("svg.courbes-comparees")).toHaveLength(1);
    expect(container.querySelectorAll("polyline")).toHaveLength(6);
    expect(container.querySelector(".petits-multiples")).toBeNull();
  });

  it("compare huit hôpitaux en petits multiples à la même échelle, doublés du tableau (ST-72, CA-3 et CA-4)", async () => {
    // Arrange
    const liste = installations(8);

    // Act
    const { container } = rendreAvecTraductions(<CourbesComparees comparaison={comparaison(liste)} installations={liste} />);

    // Assert
    expect(screen.getByText("Une petite courbe par installation, à la même échelle")).toBeInTheDocument();
    const multiples = within(container.querySelector(".petits-multiples") as HTMLElement).getAllByRole("listitem");
    expect(multiples.map((multiple) => multiple.querySelector(".titre-multiple")?.textContent))
      .toEqual(liste.map((installation) => `${installation.code} — ${installation.nom}`));
    expect(container.querySelectorAll("svg.courbes-comparees")).toHaveLength(8);
    expect([...container.querySelectorAll("polyline")].map((ligne) => ligne.getAttribute("class"))).toEqual(Array(8).fill("serie-0"));
    expect(container.querySelector("polyline")?.getAttribute("points")).toBe("0,100 24,87");
    const tableau = screen.getByRole("table", { name: "Courbes comparées, pas alignés par rang" });
    expect(within(tableau).getAllByRole("columnheader")).toHaveLength(9);
    expect(await violations(container)).toEqual([]);
  });
});
