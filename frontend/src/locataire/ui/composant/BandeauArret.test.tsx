import { screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { ArretsPlanifiesMemoire } from "../../../test/ArretsPlanifiesMemoire";
import { rendreRoute, sessionPlateforme } from "../../../test/rendu";

const ARRET = { id: "a-1", debut: "2099-12-10T07:00:00.000Z", fin: "2099-12-10T09:00:00.000Z", messageFr: "Mise à jour de la plateforme",
  messageEn: "Platform update" };

describe("BandeauArret (ST-41, UI-79)", () => {
  it("annonce l'arrêt à l'utilisateur du tenant, en français, sur l'écran d'accueil", async () => {
    // Arrange
    const arretsPlanifies = new ArretsPlanifiesMemoire([ARRET]);

    // Act
    const { container } = rendreRoute("/", { arretsPlanifies });

    // Assert
    const bandeau = await screen.findByRole("region", { name: "Arrêt planifié de la plateforme" }, { timeout: 5000 });
    expect(bandeau).toHaveTextContent("Mise à jour de la plateforme");
    expect(bandeau).toHaveTextContent(/Interruption du service du .+ au .+/);
    expect(await violations(container)).toEqual([]);
  });

  it("affiche le message anglais dans l'interface anglaise", async () => {
    // Arrange
    const arretsPlanifies = new ArretsPlanifiesMemoire([ARRET]);

    // Act
    rendreRoute("/", { arretsPlanifies, langue: "en-CA" });

    // Assert
    const bandeau = await screen.findByRole("region", { name: "Planned platform outage" }, { timeout: 5000 });
    expect(bandeau).toHaveTextContent("Platform update");
  });

  it("n'affiche rien sans arrêt annoncé", async () => {
    // Arrange
    const arretsPlanifies = new ArretsPlanifiesMemoire([]);

    // Act
    rendreRoute("/", { arretsPlanifies });

    // Assert
    expect(await screen.findByRole("heading", { level: 1 }, { timeout: 5000 })).toBeInTheDocument();
    expect(screen.queryByRole("region", { name: "Arrêt planifié de la plateforme" })).not.toBeInTheDocument();
    expect(arretsPlanifies.lectures).toBe(1);
  });

  it("ne lit ni n'affiche le bandeau d'un tenant pour la console de la plateforme", async () => {
    // Arrange
    const arretsPlanifies = new ArretsPlanifiesMemoire([ARRET]);

    // Act
    rendreRoute("/plateforme/arrets", { session: sessionPlateforme(), arretsPlanifies });

    // Assert
    expect(await screen.findByRole("heading", { name: "Arrêts planifiés", level: 1 }, { timeout: 5000 })).toBeInTheDocument();
    expect(screen.queryByRole("region", { name: "Arrêt planifié de la plateforme" })).not.toBeInTheDocument();
    expect(arretsPlanifies.lectures).toBe(0);
  });
});
