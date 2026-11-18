import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { PlateformeMemoire } from "../../../test/PlateformeMemoire";
import { rendreRoute, sessionPlateforme } from "../../../test/rendu";
import type { Offre } from "../../domaine/modele/Locataire";

const ESSENTIELLE: Offre = { id: "o-1", code: "essentielle", nom: "Essentielle", modulesInclus: ["surveillance"], modulesOptionnels: ["alerte"],
  licencesIncluses: 10, plafondLicences: 15 };

function memoire(offres: readonly Offre[]): PlateformeMemoire {
  const plateforme = new PlateformeMemoire();
  plateforme.catalogueOffres = [...offres];
  return plateforme;
}

describe("PageOffres", () => {
  it("refuse une composition sans le module requis puis crée l'offre et la liste (CA-1, CA-2)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/plateforme/offres", { session: sessionPlateforme(), plateforme: memoire([]) });
    expect(await screen.findByText("Aucune offre au catalogue.", {}, { timeout: 5000 })).toBeInTheDocument();
    await utilisateur.click(screen.getByRole("button", { name: "Nouvelle offre" }));
    const modale = screen.getByRole("dialog");
    await utilisateur.type(within(modale).getByLabelText("Code de l'offre"), "essentielle");
    await utilisateur.type(within(modale).getByLabelText("Nom de l'offre"), "Offre essentielle");
    await utilisateur.type(within(modale).getByLabelText("Licences incluses"), "10");
    await utilisateur.selectOptions(within(modale).getByLabelText("Porteurs de BMR et alertes"), "Inclus");
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer l'offre" }));
    expect(await within(modale).findByText("Un module de l'offre a besoin d'un module qu'elle ne comprend pas : ajoutez le module requis."))
      .toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
    await utilisateur.selectOptions(within(modale).getByLabelText("Surveillance et registre des cas"), "Inclus");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer l'offre" }));

    // Assert
    expect(await screen.findByRole("row", { name: /essentielle Offre essentielle Surveillance et registre des cas, Porteurs de BMR et alertes — 10 Aucun plafond/ })).toBeInTheDocument();
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("modifie le nom d'une offre attribuée mais refuse d'en changer les modules (règle 6)", async () => {
    // Arrange
    const plateforme = memoire([ESSENTIELLE, { ...ESSENTIELLE, id: "o-2", code: "complete", nom: "Complète" }]);
    plateforme.abonnements.set("t-1", "o-1");
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/plateforme/offres", { session: sessionPlateforme(), plateforme });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier l'offre Essentielle" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog");
    await utilisateur.selectOptions(within(modale).getByLabelText("Porteurs de BMR et alertes"), "Non compris");
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer l'offre" }));
    expect(await within(modale).findByText("Cette offre est attribuée à un tenant : ses modules ne changent plus. Créez une nouvelle offre."))
      .toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
    await utilisateur.selectOptions(within(modale).getByLabelText("Porteurs de BMR et alertes"), "Optionnel");
    await utilisateur.clear(within(modale).getByLabelText("Nom de l'offre"));
    await utilisateur.type(within(modale).getByLabelText("Nom de l'offre"), "Essentielle 2028");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer l'offre" }));

    // Assert
    expect(await screen.findByRole("cell", { name: "Essentielle 2028" })).toBeInTheDocument();
    expect(plateforme.catalogueOffres[0]?.plafondLicences).toBe(15);
  });

  it("oublie l'erreur d'une saisie abandonnée", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/offres", { session: sessionPlateforme(), plateforme: memoire([]) });
    await utilisateur.click(await screen.findByRole("button", { name: "Nouvelle offre" }, { timeout: 5000 }));
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Enregistrer l'offre" }));
    expect(await screen.findByText("Saisissez un code de 2 à 40 caractères : minuscules, chiffres et tirets.")).toBeInTheDocument();
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Annuler" }));

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Nouvelle offre" }));

    // Assert
    expect(within(screen.getByRole("dialog")).queryByText("Saisissez un code de 2 à 40 caractères : minuscules, chiffres et tirets."))
      .not.toBeInTheDocument();
  });

  it("annonce un refus de lecture du catalogue", async () => {
    // Arrange
    const plateforme = memoire([]);
    plateforme.estOffresRefusees = true;

    // Act
    rendreRoute("/plateforme/offres", { session: sessionPlateforme(), plateforme });

    // Assert
    expect(await screen.findByRole("alert", {}, { timeout: 5000 })).toBeInTheDocument();
  });
});
