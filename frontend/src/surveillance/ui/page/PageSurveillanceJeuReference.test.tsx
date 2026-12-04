import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { violations } from "../../../test/accessibilite";
import { rendreRoute } from "../../../test/rendu";
import { SurveillanceMemoire } from "../../../test/SurveillanceMemoire";
import type { JeuReference } from "../../domaine/modele/Surveillance";

const CHEMIN = "/administration/surveillance";
const JEU: JeuReference = { revision: "exemple-2026-12", definitions: [
  { code: "bacteriemie-sarm", libelles: { "fr-CA": "Bactériémie à SARM", "en-CA": "MRSA bacteremia" }, etat: "NOUVELLE", manquants: [] },
  { code: "dacd", libelles: { "fr-CA": "DACD" }, etat: "MODIFIEE", manquants: [] },
  { code: "colonisation-erv", libelles: { "fr-CA": "Colonisation à ERV" }, etat: "A_COMPLETER", manquants: ["programme:BMR", "ORGANISME:ERV"] },
] };

function memoire(jeu: JeuReference | null = JEU): SurveillanceMemoire {
  const surveillance = new SurveillanceMemoire();
  surveillance.jeuReference = jeu;
  return surveillance;
}

describe("PageSurveillance — jeu de référence (ST-31)", () => {
  it("montre la révision, l'état de chaque définition et les codes manquants", async () => {
    // Act
    const { container } = rendreRoute(CHEMIN, { surveillance: memoire() });

    // Assert
    const tableau = await screen.findByRole("table", { name: "Définitions du jeu de référence et leur état dans votre tenant" },
      { timeout: 5000 });
    expect(screen.getByText("Révision exemple-2026-12")).toBeInTheDocument();
    expect(within(tableau).getByRole("row", { name: /colonisation-erv/ })).toHaveTextContent("À compléter");
    expect(within(tableau).getByRole("cell", { name: "programme:BMR, ORGANISME:ERV" })).toBeInTheDocument();
    expect(within(tableau).getByRole("row", { name: /dacd/ })).toHaveTextContent("Modifiée");
    expect(screen.getByRole("button", { name: "Importer 2 définitions en brouillons" })).toBeEnabled();
    expect(await violations(container)).toEqual([]);
  });

  it("importe après confirmation en modale et met l'état à jour", async () => {
    // Arrange
    const surveillance = memoire();
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute(CHEMIN, { surveillance });
    await utilisateur.click(await screen.findByRole("button", { name: "Importer 2 définitions en brouillons" }, { timeout: 5000 }));
    expect(await violations(container)).toEqual([]);

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Confirmer l'import" }));

    // Assert
    expect(await screen.findByRole("button", { name: "Importer 0 définition en brouillon" })).toBeDisabled();
    expect(surveillance.importations).toBe(1);
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("annonce l'échec de l'import dans la modale", async () => {
    // Arrange
    const surveillance = memoire();
    surveillance.importerJeuReference = () => Promise.reject(new ErreurApi(403, "commun.securite.acces-refuse", []));
    const utilisateur = userEvent.setup();
    rendreRoute(CHEMIN, { surveillance });
    await utilisateur.click(await screen.findByRole("button", { name: "Importer 2 définitions en brouillons" }, { timeout: 5000 }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Confirmer l'import" }));

    // Assert
    expect(await within(screen.getByRole("dialog")).findByRole("alert")).toBeInTheDocument();
  });

  it("dit qu'aucun jeu n'est livré", async () => {
    // Act
    rendreRoute(CHEMIN, { surveillance: memoire(null) });

    // Assert
    expect(await screen.findByText("Aucun jeu de définitions de référence n'est livré avec cette installation.", {},
      { timeout: 5000 })).toBeInTheDocument();
  });

  it("annonce une erreur de lecture du jeu", async () => {
    // Arrange
    const surveillance = memoire();
    surveillance.lireJeuReference = () => Promise.reject(new ErreurApi(500, "commun.erreur-interne", []));

    // Act
    rendreRoute(CHEMIN, { surveillance });

    // Assert
    const section = await screen.findByRole("region", { name: "Jeu de définitions de référence (INSPQ)" }, { timeout: 5000 });
    expect(await within(section).findByRole("alert")).toBeInTheDocument();
  });

  it("affiche les libellés dans la langue de l'interface", async () => {
    // Act
    rendreRoute(CHEMIN, { surveillance: memoire(), langue: "en-CA" });

    // Assert
    expect(await screen.findByRole("cell", { name: "MRSA bacteremia" }, { timeout: 5000 })).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Import 2 definitions as drafts" })).toBeInTheDocument();
  });
});
