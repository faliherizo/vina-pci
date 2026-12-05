import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import type { CleExtraction } from "../../domaine/modele/CleExtraction";
import { violations } from "../../../test/accessibilite";
import { ExtractionMemoire } from "../../../test/ExtractionMemoire";
import { rendreRoute } from "../../../test/rendu";

const ACTIVE: CleExtraction = { id: "c-1", libelle: "Classeur mensuel", etat: "ACTIVE", emiseLe: "2026-12-01T14:00:00Z",
  expireLe: "2026-12-31T14:00:00Z", revoqueeLe: null, derniereUtilisation: "2026-12-04T09:30:00Z" };
const REVOQUEE: CleExtraction = { ...ACTIVE, id: "c-2", libelle: "Ancien tableau", etat: "REVOQUEE", revoqueeLe: "2026-11-20T10:00:00Z",
  derniereUtilisation: null };

function rendre(extraction: ExtractionMemoire) {
  return rendreRoute("/analytique/extraction", { extraction });
}

async function ouvrirEmission() {
  const utilisateur = userEvent.setup();
  const extraction = new ExtractionMemoire();
  const rendu = rendre(extraction);
  await utilisateur.click(await screen.findByRole("button", { name: "Émettre une clé" }));
  return { utilisateur, extraction, rendu, modale: screen.getByRole("dialog", { name: "Émettre une clé d'extraction" }) };
}

describe("PageClesExtraction (ST-45, ADR 0049)", () => {
  it("liste les clés avec leur état et ne propose la révocation que pour une clé active, sans violation", async () => {
    // Act
    const { container } = rendre(new ExtractionMemoire([ACTIVE, REVOQUEE]));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Mes clés d'extraction" });
    expect(within(tableau).getByRole("rowheader", { name: "Classeur mensuel" })).toBeInTheDocument();
    expect(within(tableau).getByText("Révoquée")).toBeInTheDocument();
    expect(within(tableau).getByText("Jamais")).toBeInTheDocument();
    expect(within(tableau).getByRole("button", { name: "Révoquer : Classeur mensuel" })).toBeInTheDocument();
    expect(within(tableau).queryByRole("button", { name: "Révoquer : Ancien tableau" })).not.toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("annonce l'absence de clé", async () => {
    // Act
    rendre(new ExtractionMemoire());

    // Assert
    expect(await screen.findByText("Vous n'avez émis aucune clé.")).toBeInTheDocument();
  });

  it("dit quoi corriger quand le libellé manque, sans violation", async () => {
    // Arrange
    const { utilisateur, modale, rendu } = await ouvrirEmission();

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Émettre la clé" }));

    // Assert
    expect(await within(modale).findAllByText("Nommez la clé (1 à 80 caractères) pour la reconnaître dans votre liste."))
      .not.toHaveLength(0);
    expect(within(modale).getByLabelText("Libellé de la clé")).toHaveAttribute("aria-invalid", "true");
    expect(await violations(rendu.container)).toEqual([]);
  });

  it("montre la clé une seule fois avec la requête Power Query, sans violation", async () => {
    // Arrange
    const { utilisateur, modale, extraction, rendu } = await ouvrirEmission();
    await utilisateur.type(within(modale).getByLabelText("Libellé de la clé"), "Classeur mensuel");
    await utilisateur.type(within(modale).getByLabelText(/Durée de validité/), "7");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Émettre la clé" }));

    // Assert
    expect(await within(modale).findByLabelText("Clé d'extraction")).toHaveValue("pci_ext_tenant_c-1.secret-fictif");
    expect(within(modale).getByLabelText(/Requête Power Query/))
      .toHaveDisplayValue(/Authorization = "Bearer pci_ext_tenant_c-1\.secret-fictif"/);
    expect(within(modale).getByRole("status")).toHaveTextContent("elle ne sera plus jamais affichée");
    expect(extraction.emises).toEqual([{ libelle: "Classeur mensuel", joursValidite: "7" }]);
    expect(await violations(rendu.container)).toEqual([]);
  });

  it("efface la clé à la fermeture et la liste la compte", async () => {
    // Arrange
    const { utilisateur, modale } = await ouvrirEmission();
    await utilisateur.type(within(modale).getByLabelText("Libellé de la clé"), "Classeur mensuel");
    await utilisateur.click(within(modale).getByRole("button", { name: "Émettre la clé" }));
    await within(modale).findByLabelText("Clé d'extraction");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Fermer" }));

    // Assert
    expect(await screen.findByRole("rowheader", { name: "Classeur mensuel" })).toBeInTheDocument();
    expect(screen.queryByText("pci_ext_tenant_c-1.secret-fictif")).not.toBeInTheDocument();
  });

  it("révoque une clé après confirmation, sans violation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendre(new ExtractionMemoire([ACTIVE, { ...REVOQUEE, etat: "EXPIREE", revoqueeLe: null }]));
    await utilisateur.click(await screen.findByRole("button", { name: "Révoquer : Classeur mensuel" }));
    const modale = screen.getByRole("dialog", { name: "Révoquer la clé d'extraction" });
    expect(await violations(container)).toEqual([]);

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Confirmer la révocation" }));

    // Assert
    expect(await screen.findByText("Révoquée")).toBeInTheDocument();
    expect(screen.getByText("Expirée")).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "Révoquer : Classeur mensuel" })).not.toBeInTheDocument();
  });

  it("dit pourquoi une révocation échoue", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const extraction = new ExtractionMemoire([ACTIVE]);
    rendre(extraction);
    await utilisateur.click(await screen.findByRole("button", { name: "Révoquer : Classeur mensuel" }));
    extraction.cles = [];

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Confirmer la révocation" }));

    // Assert
    expect(await screen.findByText("Clé d'extraction introuvable.")).toBeInTheDocument();
  });
});
