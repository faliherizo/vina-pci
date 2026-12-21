import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { IncidentMemoire } from "../../../test/IncidentMemoire";
import { rendreRoute } from "../../../test/rendu";
import { versSaisieLocale } from "../../domaine/regle/saisieDate";
import { evenement } from "./PageSecurite.test";

describe("PageEvenementSecurite", () => {
  it("présente les six rubriques puis les complète en modale (ST-12 a, règle 4)", async () => {
    // Arrange
    const incident = new IncidentMemoire();
    incident.evenements = [evenement(4)];
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/administration/securite/e-4", { incident });
    expect(await screen.findByRole("heading", { level: 1, name: "Événement de sécurité : Accès anormal" }, { timeout: 5000 })).toBeInTheDocument();
    expect(screen.getByText("4, dont 4 au Québec")).toBeInTheDocument();
    await utilisateur.click(screen.getByRole("button", { name: "Compléter les rubriques" }));
    const modale = screen.getByRole("dialog");
    await utilisateur.clear(within(modale).getByLabelText("Mesures prises ou envisagées"));
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer les rubriques" }));
    expect(await within(modale).findByText("Complétez les six rubriques : textes non vides, période dans l'ordre, nombres de personnes cohérents."))
      .toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
    await utilisateur.type(within(modale).getByLabelText("Mesures prises ou envisagées"), "Compte suspendu");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer les rubriques" }));

    // Assert
    expect(await screen.findByText("Compte suspendu")).toBeInTheDocument();
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("clôt par le rapport post-événement et n'offre plus aucune action (CA-4)", async () => {
    // Arrange
    const incident = new IncidentMemoire();
    incident.evenements = [evenement(2)];
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/securite/e-2", { incident });
    await utilisateur.click(await screen.findByRole("button", { name: "Clore par le rapport post-événement" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog");
    await utilisateur.click(within(modale).getByRole("button", { name: "Clore par le rapport post-événement" }));
    expect(await within(modale).findByText("Complétez cette partie du rapport post-événement.")).toBeInTheDocument();
    await utilisateur.type(within(modale).getByLabelText("Causes"), "Session partagée");
    await utilisateur.type(within(modale).getByLabelText("Actions entreprises"), "Compte suspendu");
    await utilisateur.type(within(modale).getByLabelText("Mesures pour éviter un nouvel événement"), "Verrouillage automatique");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Clore par le rapport post-événement" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 2, name: "Rapport post-événement" })).toBeInTheDocument();
    expect(screen.getByText("Verrouillage automatique")).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "Compléter les rubriques" })).not.toBeInTheDocument();
  });

  it("annonce un événement introuvable", async () => {
    // Act
    rendreRoute("/administration/securite/e-inconnu", { incident: new IncidentMemoire() });

    // Assert
    expect(await screen.findByText("Cet événement de sécurité est introuvable.", {}, { timeout: 5000 })).toBeInTheDocument();
  });

  it("préremplit les huit champs des valeurs actuelles, les dates à l'heure locale du poste (ST-12 a, règle 4)", async () => {
    // Arrange
    const incident = new IncidentMemoire();
    incident.evenements = [evenement(4)];
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/securite/e-4", { incident });

    // Act
    await utilisateur.click(await screen.findByRole("button", { name: "Compléter les rubriques" }, { timeout: 5000 }));

    // Assert
    const modale = screen.getByRole("dialog", { name: "Compléter les rubriques" });
    expect(Object.fromEntries(new FormData(within(modale).getByRole("button", { name: "Enregistrer les rubriques" }).closest("form") ?? undefined)))
      .toEqual({ renseignementsVises: "Identifiants de 4 dossiers", circonstances: "Démasquages répétés",
        periodeDebut: versSaisieLocale("2026-11-12T20:00:00Z"), periodeFin: versSaisieLocale("2026-11-12T21:00:00Z"),
        priseConnaissance: versSaisieLocale("2026-11-12T21:00:00Z"), personnesConcernees: "4", personnesAuQuebec: "4",
        mesures: "Signalement immédiat" });
    expect(within(modale).getByLabelText("Début de l'événement")).toHaveAttribute("type", "datetime-local");
    expect(within(modale).getByLabelText("Fin de l'événement")).toHaveAttribute("type", "datetime-local");
    expect(within(modale).getByLabelText("Prise de connaissance")).toHaveAttribute("type", "datetime-local");
    expect(within(modale).getByLabelText("Personnes concernées")).not.toHaveAttribute("type", "datetime-local");
  });

  it.each([["vide", "{Backspace}", -1], ["non entier", "2,5", -1], ["entouré d'espaces", " 7 ", 7]])(
    "transmet un nombre de personnes %s tel que le serveur le jugera", async (_cas, saisie, attendu) => {
      // Arrange
      const incident = new IncidentMemoire();
      incident.evenements = [evenement(4)];
      const utilisateur = userEvent.setup();
      rendreRoute("/administration/securite/e-4", { incident });
      await utilisateur.click(await screen.findByRole("button", { name: "Compléter les rubriques" }, { timeout: 5000 }));
      const modale = screen.getByRole("dialog");
      await utilisateur.clear(within(modale).getByLabelText("Dont résidant au Québec"));
      await utilisateur.type(within(modale).getByLabelText("Dont résidant au Québec"), saisie);

      // Act
      await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer les rubriques" }));

      // Assert
      await waitFor(() => { expect(incident.evenements[0]?.rubriques.personnesAuQuebec).toBe(attendu); });
      expect(incident.evenements[0]?.rubriques).toMatchObject({ renseignementsVises: "Identifiants de 4 dossiers",
        circonstances: "Démasquages répétés", periodeDebut: "2026-11-12T20:00:00.000Z", periodeFin: "2026-11-12T21:00:00.000Z",
        priseConnaissance: "2026-11-12T21:00:00.000Z", personnesConcernees: 4, mesures: "Signalement immédiat" });
    });
});
