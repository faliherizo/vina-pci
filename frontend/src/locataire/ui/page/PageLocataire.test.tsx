import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { PlateformeMemoire } from "../../../test/PlateformeMemoire";
import { rendreRoute, sessionPlateforme } from "../../../test/rendu";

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
    const { container } = rendreRoute("/plateforme/locataires/t-1", { session: sessionPlateforme(), plateforme });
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
    const { container } = rendreRoute("/plateforme/locataires/t-1", { session: sessionPlateforme(), plateforme });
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
    rendreRoute("/plateforme/locataires/t-inconnu", { session: sessionPlateforme(), plateforme: new PlateformeMemoire() });

    // Assert
    expect(await screen.findByText("Ce tenant est introuvable.", {}, { timeout: 5000 })).toBeInTheDocument();
  });

  it("annonce un refus de lecture de la destruction", async () => {
    // Arrange
    const plateforme = memoire("SUSPENDU");
    plateforme.estRefuse = true;

    // Act
    rendreRoute("/plateforme/locataires/t-1", { session: sessionPlateforme(), plateforme });

    // Assert
    expect(await screen.findByText("Vous n'avez pas la permission pour cette action.", {}, { timeout: 5000 })).toBeInTheDocument();
    expect(screen.getByRole("heading", { level: 2, name: "Destruction des données" })).toBeInTheDocument();
  });

  it("liste les modules du tenant avec leur état et le socle (MT-10 a, CA-1)", async () => {
    // Arrange
    const plateforme = memoire("ACTIF");
    plateforme.inactifs.set("t-1", ["alerte"]);

    // Act
    const { container } = rendreRoute("/plateforme/locataires/t-1", { session: sessionPlateforme(), plateforme });

    // Assert
    const tableau = await screen.findByRole("table", { name: "Modules du tenant et leur état" }, { timeout: 5000 });
    expect(within(tableau).getByRole("row", { name: /Porteurs de BMR et alertes Désactivé Surveillance et registre des cas/ })).toBeInTheDocument();
    expect(within(tableau).getByRole("row", { name: /Utilisateurs et rôles Socle, toujours actif/ })).toBeInTheDocument();
    expect(within(tableau).getByRole("row", { name: /Surveillance et registre des cas Actif/ })).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("désactive un module décoché dans la modale, sans toucher au socle (CA-2)", async () => {
    // Arrange
    const plateforme = memoire("ACTIF");
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/plateforme/locataires/t-1", { session: sessionPlateforme(), plateforme });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier les modules" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog");
    expect(within(modale).getByRole("checkbox", { name: /Utilisateurs et rôles/ })).toBeDisabled();
    expect(await violations(container)).toEqual([]);
    await utilisateur.click(within(modale).getByRole("checkbox", { name: "Porteurs de BMR et alertes" }));

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer les modules" }));

    // Assert
    expect(await screen.findByRole("row", { name: /Porteurs de BMR et alertes Désactivé/ })).toBeInTheDocument();
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    expect(plateforme.inactifs.get("t-1")).toEqual(["alerte"]);
  });

  it("explique sous la liste qu'un module encore requis ne peut pas être désactivé (CA-4)", async () => {
    // Arrange
    const plateforme = memoire("ACTIF");
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/plateforme/locataires/t-1", { session: sessionPlateforme(), plateforme });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier les modules" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog");
    await utilisateur.click(within(modale).getByRole("checkbox", { name: "Surveillance et registre des cas" }));

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer les modules" }));

    // Assert
    expect(await within(modale).findByRole("group", { name: "Modules actifs" })).toHaveAccessibleDescription(
      "Un module actif a besoin d'un module que vous désactivez : désactivez-le aussi, ou gardez le module requis.");
    expect(await violations(container)).toEqual([]);
  });

  it("oublie le refus en fermant la modale", async () => {
    // Arrange
    const plateforme = memoire("ACTIF");
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/locataires/t-1", { session: sessionPlateforme(), plateforme });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier les modules" }, { timeout: 5000 }));
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("checkbox", { name: "Surveillance et registre des cas" }));
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Enregistrer les modules" }));
    await screen.findAllByText(/Un module actif a besoin/);
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Annuler" }));

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Modifier les modules" }));

    // Assert
    expect(within(screen.getByRole("dialog")).queryByText(/Un module actif a besoin/)).not.toBeInTheDocument();
  });

  it("présente décoché un module déjà désactivé", async () => {
    // Arrange
    const plateforme = memoire("ACTIF");
    plateforme.inactifs.set("t-1", ["alerte"]);
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/locataires/t-1", { session: sessionPlateforme(), plateforme });

    // Act
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier les modules" }, { timeout: 5000 }));

    // Assert
    expect(within(screen.getByRole("dialog")).getByRole("checkbox", { name: "Porteurs de BMR et alertes" })).not.toBeChecked();
    expect(within(screen.getByRole("dialog")).getByRole("checkbox", { name: "Surveillance et registre des cas" })).toBeChecked();
  });

  it("signale un accès refusé aux modules du tenant", async () => {
    // Arrange
    const plateforme = memoire("ACTIF");
    plateforme.estModulesRefuses = true;

    // Act
    rendreRoute("/plateforme/locataires/t-1", { session: sessionPlateforme(), plateforme });

    // Assert
    expect(await screen.findByText("Vous n'avez pas la permission pour cette action.", {}, { timeout: 5000 })).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "Modifier les modules" })).not.toBeInTheDocument();
  });
});

