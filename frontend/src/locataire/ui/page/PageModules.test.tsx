import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import type { Locataire } from "../../domaine/modele/Locataire";
import { violations } from "../../../test/accessibilite";
import { PlateformeMemoire } from "../../../test/PlateformeMemoire";
import { rendreRoute, sessionPlateforme } from "../../../test/rendu";

const ATTENTE = { timeout: 5000 };

function tenant(numero: number): Locataire {
  return { id: `t-${String(numero)}`, code: `cisss-${String(numero)}`, nom: `CISSS ${String(numero)}`, languesActives: ["fr-CA"],
    fuseauHoraire: "America/Toronto", administrateurInitial: "admin", statut: "ACTIF", motifSuspension: null };
}

function memoire(nombre = 1): PlateformeMemoire {
  const plateforme = new PlateformeMemoire();
  plateforme.locataires = Array.from({ length: nombre }, (_, indice) => tenant(indice + 1));
  return plateforme;
}

describe("PageModules (ST-65, CA-5, UI-94)", () => {
  it("range le catalogue par famille et invite à choisir un module", async () => {
    // Act
    const { container } = rendreRoute("/plateforme/modules", { session: sessionPlateforme(), plateforme: memoire() });

    // Assert
    expect(await screen.findByRole("heading", { level: 3, name: "Socle" }, ATTENTE)).toBeInTheDocument();
    expect(screen.getByRole("list", { name: "Surveillance et prévention" })).toHaveTextContent("Porteurs de BMR et alertes");
    expect(screen.getByText("Choisissez un module dans le catalogue.")).toBeInTheDocument();
    expect(screen.getByRole("status")).toHaveTextContent("3 modules affichés sur 3");
    expect(await violations(container)).toEqual([]);
  });

  it("filtre le catalogue sur le libellé ou le code", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/modules", { session: sessionPlateforme(), plateforme: memoire() });
    const filtre = await screen.findByLabelText("Filtrer les modules", {}, ATTENTE);

    // Act
    await utilisateur.type(filtre, "alerte");

    // Assert
    expect(screen.getByRole("status")).toHaveTextContent("1 modules affichés sur 3");
    expect(screen.queryByRole("heading", { level: 3, name: "Socle" })).not.toBeInTheDocument();
  });

  it("annonce dans la modale les modules qui dépendent du module désactivé", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/plateforme/modules?module=surveillance", { session: sessionPlateforme(), plateforme: memoire() });
    const bouton = await screen.findByRole("button", { name: "Désactiver chez cisss-1" }, ATTENTE);

    // Act
    await utilisateur.click(bouton);

    // Assert
    const modale = screen.getByRole("dialog", { name: "Désactiver le module Surveillance et registre des cas" });
    expect(await within(modale).findByText("Porteurs de BMR et alertes")).toBeInTheDocument();
    expect(within(modale).getByText("Les modules qui en dépendent seront aussi désactivés :")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("désactive un module chez un tenant avec les modules qui en dépendent", async () => {
    // Arrange
    const plateforme = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/modules?module=surveillance", { session: sessionPlateforme(), plateforme });
    await utilisateur.click(await screen.findByRole("button", { name: "Désactiver chez cisss-1" }, ATTENTE));
    const modale = screen.getByRole("dialog", { name: "Désactiver le module Surveillance et registre des cas" });
    await within(modale).findByText("Porteurs de BMR et alertes");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Désactiver le module" }));

    // Assert
    expect(await screen.findByRole("button", { name: "Activer chez cisss-1" }, ATTENTE)).toBeInTheDocument();
    expect(plateforme.inactifs.get("t-1")).toEqual(expect.arrayContaining(["surveillance", "alerte"]));
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("active un module et ses modules requis", async () => {
    // Arrange
    const plateforme = memoire();
    plateforme.inactifs.set("t-1", ["surveillance", "alerte"]);
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/modules?module=alerte", { session: sessionPlateforme(), plateforme });
    await utilisateur.click(await screen.findByRole("button", { name: "Activer chez cisss-1" }, ATTENTE));
    const modale = screen.getByRole("dialog", { name: "Activer le module Porteurs de BMR et alertes" });
    await within(modale).findByText("Les modules requis suivants seront aussi activés :");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Activer le module" }));

    // Assert
    expect(await screen.findByRole("button", { name: "Désactiver chez cisss-1" }, ATTENTE)).toBeInTheDocument();
    expect(plateforme.inactifs.get("t-1")).toEqual([]);
  });

  it("ferme la modale sans rien changer", async () => {
    // Arrange
    const plateforme = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/modules?module=alerte", { session: sessionPlateforme(), plateforme });
    await utilisateur.click(await screen.findByRole("button", { name: "Désactiver chez cisss-1" }, ATTENTE));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Annuler" }));

    // Assert
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    expect(plateforme.inactifs.has("t-1")).toBe(false);
  });

  it("affiche dans la modale le refus de lecture des modules du tenant, sans permettre de confirmer", async () => {
    // Arrange
    const plateforme = memoire();
    plateforme.estModulesRefuses = true;
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/modules?module=alerte", { session: sessionPlateforme(), plateforme });

    // Act
    await utilisateur.click(await screen.findByRole("button", { name: "Désactiver chez cisss-1" }, ATTENTE));

    // Assert
    const modale = screen.getByRole("dialog");
    expect(await within(modale).findByRole("alert")).toBeInTheDocument();
    expect(within(modale).getByRole("button", { name: "Désactiver le module" })).toBeDisabled();
  });

  it("présente un module du socle sans bascule", async () => {
    // Act
    rendreRoute("/plateforme/modules?module=identite", { session: sessionPlateforme(), plateforme: memoire() });

    // Assert
    expect(await screen.findByText(/fait partie du socle/, {}, ATTENTE)).toBeInTheDocument();
    const tableau = await screen.findByRole("table", { name: "Tenants et état du module Utilisateurs et rôles" }, ATTENTE);
    expect(within(tableau).queryByRole("button")).not.toBeInTheDocument();
    expect(within(tableau).getByRole("row", { name: /cisss-1 CISSS 1 Actif Socle, toujours actif/ })).toBeInTheDocument();
  });

  it("annonce un module absent du catalogue", async () => {
    // Act
    rendreRoute("/plateforme/modules?module=inconnu", { session: sessionPlateforme(), plateforme: memoire() });

    // Assert
    expect(await screen.findByText("Ce module n'existe pas au catalogue. Choisissez-en un dans la liste.", {}, ATTENTE)).toBeInTheDocument();
  });

  it("annonce un module sans tenant inscrit", async () => {
    // Act
    rendreRoute("/plateforme/modules?module=alerte", { session: sessionPlateforme(), plateforme: memoire(0) });

    // Assert
    expect(await screen.findByText("Aucun tenant inscrit.", {}, ATTENTE)).toBeInTheDocument();
  });

  it("pagine les tenants d'un module", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/modules?module=alerte", { session: sessionPlateforme(), plateforme: memoire(21) });
    const pagination = await screen.findByRole("navigation", { name: /Tenants et état du module Porteurs de BMR et alertes/ }, ATTENTE);

    // Act
    await utilisateur.click(within(pagination).getByRole("button", { name: /suivante/i }));

    // Assert
    expect(await screen.findByRole("link", { name: "cisss-21" }, ATTENTE)).toBeInTheDocument();
  });

  it("annonce un refus de lecture du catalogue", async () => {
    // Arrange
    const plateforme = memoire();
    plateforme.estSyntheseRefusee = true;

    // Act
    rendreRoute("/plateforme/modules", { session: sessionPlateforme(), plateforme });

    // Assert
    expect(await screen.findByRole("alert", {}, ATTENTE)).toBeInTheDocument();
  });
});
