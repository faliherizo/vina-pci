import { act, render, renderHook, screen } from "@testing-library/react";
import { useRef, type ReactNode } from "react";
import { describe, expect, it } from "vitest";
import { rendreAtteignable, useTableauxDefilables } from "./useTableauxDefilables";

const identifiant = () => "titre-fixe";

/** jsdom ne calcule aucune mise en page : les largeurs sont posées à la main. */
function tableauDeLargeurs(contenu: number, cadre: number): HTMLTableElement {
  const tableau = document.createElement("table");
  Object.defineProperty(tableau, "scrollWidth", { configurable: true, value: contenu });
  Object.defineProperty(tableau, "clientWidth", { configurable: true, value: cadre });
  return tableau;
}

/** Section titrée qui contient ce tableau. */
function sectionTitree(tableau: HTMLTableElement, titre: string, id = ""): HTMLElement {
  const section = document.createElement("section");
  const entete = document.createElement("h2");
  entete.textContent = titre;
  entete.id = id;
  section.append(entete, tableau);
  return section;
}

function Zone({ children }: { readonly children?: ReactNode }) {
  const zone = useRef<HTMLDivElement>(null);
  useTableauxDefilables(zone);
  return <div ref={zone} data-testid="zone">{children}</div>;
}

describe("rendreAtteignable", () => {
  it("rend focalisable un tableau dont le contenu dépasse le cadre", () => {
    // Arrange
    const tableau = tableauDeLargeurs(600, 330);

    // Act
    rendreAtteignable(tableau, identifiant);

    // Assert
    expect(tableau.getAttribute("tabindex")).toBe("0");
  });

  it("retire de la tabulation un tableau qui tient dans la largeur", () => {
    // Arrange
    const tableau = tableauDeLargeurs(330, 330);
    tableau.setAttribute("tabindex", "0");

    // Act
    rendreAtteignable(tableau, identifiant);

    // Assert
    expect(tableau.hasAttribute("tabindex")).toBe(false);
  });

  it("nomme un tableau débordant sans légende par le titre de sa section, auquel il donne un identifiant", () => {
    // Arrange
    const tableau = tableauDeLargeurs(600, 330);
    const section = sectionTitree(tableau, "Connecteurs");

    // Act
    rendreAtteignable(tableau, identifiant);

    // Assert
    expect(section.querySelector("h2")?.id).toBe("titre-fixe");
    expect(tableau.getAttribute("aria-labelledby")).toBe("titre-fixe");
  });

  it("garde l'identifiant existant du titre de la section", () => {
    // Arrange
    const tableau = tableauDeLargeurs(600, 330);
    sectionTitree(tableau, "Rôles", "titre-roles");

    // Act
    rendreAtteignable(tableau, identifiant);

    // Assert
    expect(tableau.getAttribute("aria-labelledby")).toBe("titre-roles");
  });

  it.each([
    ["sa légende", (tableau: HTMLTableElement) => { tableau.createCaption().textContent = "Cas"; }],
    ["son aria-label", (tableau: HTMLTableElement) => { tableau.setAttribute("aria-label", "Cas"); }],
    ["son aria-labelledby", (tableau: HTMLTableElement) => { tableau.setAttribute("aria-labelledby", "autre"); }],
  ])("laisse à un tableau débordant %s", (_cas, nommerAvant) => {
    // Arrange
    const tableau = tableauDeLargeurs(600, 330);
    nommerAvant(tableau);
    sectionTitree(tableau, "Titre");

    // Act
    rendreAtteignable(tableau, identifiant);

    // Assert
    expect(tableau.getAttribute("aria-labelledby") ?? "autre").toBe("autre");
  });

  it("nomme un tableau débordant posé à même la page par le titre de celle-ci", () => {
    // Arrange
    const tableau = tableauDeLargeurs(600, 330);
    const page = document.createElement("main");
    const titre = document.createElement("h1");
    titre.id = "titre-page";
    page.append(titre, tableau);

    // Act
    rendreAtteignable(tableau, identifiant);

    // Assert
    expect(tableau.getAttribute("aria-labelledby")).toBe("titre-page");
  });

  it("ne nomme pas un tableau débordant hors d'une section titrée et d'une page titrée", () => {
    // Arrange
    const tableau = tableauDeLargeurs(600, 330);
    document.createElement("section").append(tableau);

    // Act
    rendreAtteignable(tableau, identifiant);

    // Assert
    expect(tableau.hasAttribute("aria-labelledby")).toBe(false);
  });

  it("laisse un tableau placé dans une région défilante nommée hors de la tabulation", () => {
    // Arrange
    const tableau = tableauDeLargeurs(600, 330);
    const region = document.createElement("div");
    region.setAttribute("role", "region");
    region.append(tableau);

    // Act
    rendreAtteignable(tableau, identifiant);

    // Assert
    expect(tableau.hasAttribute("tabindex")).toBe(false);
  });
});

describe("useTableauxDefilables", () => {
  it("ajuste un tableau ajouté après le rendu de la zone, nommé par un identifiant propre à la zone", async () => {
    // Arrange
    render(<Zone />);
    const tableau = tableauDeLargeurs(600, 330);
    const section = sectionTitree(tableau, "Connecteurs");

    // Act
    await act(async () => {
      screen.getByTestId("zone").append(section);
      await Promise.resolve();
    });

    // Assert
    expect(tableau.getAttribute("tabindex")).toBe("0");
    expect(tableau.getAttribute("aria-labelledby")).toMatch(/titre-0$/);
  });

  it("réajuste les tableaux au redimensionnement de la fenêtre", () => {
    // Arrange
    render(<Zone />);
    const tableau = tableauDeLargeurs(330, 330);
    screen.getByTestId("zone").append(tableau);
    Object.defineProperty(tableau, "clientWidth", { configurable: true, value: 300 });

    // Act
    act(() => { window.dispatchEvent(new Event("resize")); });

    // Assert
    expect(tableau.getAttribute("tabindex")).toBe("0");
  });

  it("cesse d'ajuster une fois la zone démontée", () => {
    // Arrange
    const { unmount } = render(<Zone />);
    const tableau = tableauDeLargeurs(600, 330);
    screen.getByTestId("zone").append(tableau);
    unmount();

    // Act
    window.dispatchEvent(new Event("resize"));

    // Assert
    expect(tableau.hasAttribute("tabindex")).toBe(false);
  });

  it("n'ajuste rien sans zone rendue", () => {
    // Arrange
    const tableau = tableauDeLargeurs(600, 330);
    document.body.append(tableau);

    // Act
    renderHook(() => { useTableauxDefilables({ current: null }); });

    // Assert
    expect(tableau.hasAttribute("tabindex")).toBe(false);
    tableau.remove();
  });
});
