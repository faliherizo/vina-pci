import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { PlateformeMemoire } from "../../../test/PlateformeMemoire";
import { rendreRoute, SESSION_PLATEFORME } from "../../../test/rendu";

function memoire(statut: "ACTIF" | "SUSPENDU"): PlateformeMemoire {
  const plateforme = new PlateformeMemoire();
  plateforme.locataires = [{ id: "t-1", code: "cisss", nom: "CISSS de l'Outaouais", languesActives: ["fr-CA", "en-CA"],
    fuseauHoraire: "America/Toronto", administrateurInitial: "admin@cisss", statut,
    motifSuspension: statut === "SUSPENDU" ? "Fin du contrat signé" : null }];
  return plateforme;
}

describe("PageLocataire", () => {
  it("suspend un tenant actif avec un motif, puis le réactive (CA-3)", async () => {
    // Arrange
    const plateforme = memoire("ACTIF");
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/plateforme/locataires/t-1", { session: SESSION_PLATEFORME, plateforme });
    expect(await screen.findByText("Suspendez le tenant avant de pouvoir demander la destruction de ses données.", {}, { timeout: 5000 }))
      .toBeInTheDocument();
    await utilisateur.click(screen.getByRole("button", { name: "Suspendre le tenant" }));
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Suspendre" }));
    expect(await screen.findByText("Indiquez un motif de 10 à 500 caractères.")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
    await utilisateur.type(within(screen.getByRole("dialog")).getByLabelText("Motif"), "Contrat résilié par l'établissement");
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Suspendre" }));
    await utilisateur.click(await screen.findByRole("button", { name: "Réactiver le tenant" }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Réactiver" }));

    // Assert
    expect(await screen.findByRole("button", { name: "Suspendre le tenant" })).toBeInTheDocument();
    expect(plateforme.locataires[0]?.statut).toBe("ACTIF");
  });

  it("refuse l'approbation par le demandeur puis atteste la destruction approuvée par une autre personne (CA-4)", async () => {
    // Arrange
    const plateforme = memoire("SUSPENDU");
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/plateforme/locataires/t-1", { session: SESSION_PLATEFORME, plateforme });
    await utilisateur.click(await screen.findByRole("button", { name: "Demander la destruction" }, { timeout: 5000 }));
    const demande = screen.getByRole("dialog");
    await utilisateur.type(within(demande).getByLabelText("Motif"), "Fin du contrat signé");
    await utilisateur.type(within(demande).getByLabelText("Code du tenant (confirmation)"), "autre");
    await utilisateur.click(within(demande).getByRole("button", { name: "Demander la destruction" }));
    expect(await within(demande).findByText("Retapez exactement le code du tenant pour confirmer sa destruction.")).toBeInTheDocument();
    await utilisateur.clear(within(demande).getByLabelText("Code du tenant (confirmation)"));
    await utilisateur.type(within(demande).getByLabelText("Code du tenant (confirmation)"), "cisss");
    await utilisateur.click(within(demande).getByRole("button", { name: "Demander la destruction" }));
    await utilisateur.click(await screen.findByRole("button", { name: "Approuver la destruction" }));
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Détruire définitivement" }));
    expect(await screen.findByText("La destruction doit être approuvée par une autre personne que le demandeur.")).toBeInTheDocument();
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Annuler" }));
    plateforme.operateur = "operateur-b";
    await utilisateur.click(screen.getByRole("button", { name: "Approuver la destruction" }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Détruire définitivement" }));

    // Assert
    expect(await screen.findByText("Destruction exécutée : 4 lignes détruites.")).toBeInTheDocument();
    expect(screen.getByRole("row", { name: "patient.patient 3" })).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "Réactiver le tenant" })).not.toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("annonce un tenant introuvable", async () => {
    // Act
    rendreRoute("/plateforme/locataires/t-inconnu", { session: SESSION_PLATEFORME, plateforme: new PlateformeMemoire() });

    // Assert
    expect(await screen.findByText("Ce tenant est introuvable.", {}, { timeout: 5000 })).toBeInTheDocument();
  });

  it("annonce un refus de lecture de la destruction", async () => {
    // Arrange
    const plateforme = memoire("SUSPENDU");
    plateforme.estRefuse = true;

    // Act
    rendreRoute("/plateforme/locataires/t-1", { session: SESSION_PLATEFORME, plateforme });

    // Assert
    expect(await screen.findByText("Vous n'avez pas la permission pour cette action.", {}, { timeout: 5000 })).toBeInTheDocument();
    expect(screen.getByRole("heading", { level: 2, name: "Destruction des données" })).toBeInTheDocument();
  });
});
