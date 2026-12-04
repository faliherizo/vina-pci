import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { violations } from "../../../test/accessibilite";
import { PlateformeMemoire } from "../../../test/PlateformeMemoire";
import { rendreRoute, sessionPlateforme } from "../../../test/rendu";

const AVIS = { id: "a-9", debut: "2099-12-10T07:00:00.000Z", fin: "2099-12-10T09:00:00.000Z", messageFr: "Mise à niveau", messageEn: "Upgrade",
  tousLesLocataires: false, locataires: ["t-1"], publieLe: "2099-12-01T12:00:00.000Z", retireLe: null };

function memoire(): PlateformeMemoire {
  const plateforme = new PlateformeMemoire();
  plateforme.locataires = [{ id: "t-1", code: "cisss-a", nom: "CISSS A", languesActives: ["fr-CA"], fuseauHoraire: "America/Toronto",
    administrateurInitial: "admin", statut: "ACTIF", motifSuspension: null }];
  return plateforme;
}

describe("PageArrets (ST-41, UI-78)", () => {
  it("refuse une saisie incomplète champ par champ, puis publie un avis pour un tenant désigné", async () => {
    // Arrange
    const plateforme = memoire();
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/plateforme/arrets", { session: sessionPlateforme(), plateforme });
    await utilisateur.click(await screen.findByRole("button", { name: "Publier un avis d'arrêt" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog");
    await utilisateur.click(within(modale).getByRole("button", { name: "Publier l'avis" }));
    expect(await within(modale).findAllByText("Saisissez le début et la fin de l'arrêt.")).not.toHaveLength(0);
    expect(await violations(container)).toEqual([]);
    await utilisateur.type(within(modale).getByLabelText("Début de l'arrêt"), "2099-12-10T02:00");
    await utilisateur.type(within(modale).getByLabelText("Fin de l'arrêt"), "2099-12-10T04:00");
    await utilisateur.type(within(modale).getByLabelText("Message en français"), "Mise à jour de la plateforme");
    await utilisateur.type(within(modale).getByLabelText("Message en anglais"), "Platform update");
    await utilisateur.click(within(modale).getByLabelText("Tenants désignés"));
    await utilisateur.click(await within(modale).findByLabelText("CISSS A"));
    await utilisateur.click(within(modale).getByLabelText("CISSS A"));
    await utilisateur.click(within(modale).getByLabelText("CISSS A"));
    expect(await violations(container)).toEqual([]);

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Publier l'avis" }));

    // Assert
    expect(await screen.findByRole("row", { name: /Mise à jour de la plateforme 1 tenant À venir/ })).toBeInTheDocument();
    expect(plateforme.avisArretPlateforme[0]?.locataires).toEqual(["t-1"]);
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("refuse un avis publié moins de 24 heures avant l'arrêt et une cible vide", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/arrets", { session: sessionPlateforme(), plateforme: memoire() });
    await utilisateur.click(await screen.findByRole("button", { name: "Publier un avis d'arrêt" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog");
    await utilisateur.type(within(modale).getByLabelText("Début de l'arrêt"), "2020-01-01T02:00");
    await utilisateur.click(within(modale).getByRole("button", { name: "Publier l'avis" }));
    expect(await within(modale).findByText(/Publiez l'avis au moins 24 heures avant le début de l'arrêt : reportez le début/)).toBeInTheDocument();
    await utilisateur.click(within(modale).getByLabelText("Tenants désignés"));

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Publier l'avis" }));

    // Assert
    expect(await within(modale).findAllByText("Choisissez tous les tenants ou cochez au moins un tenant.")).not.toHaveLength(0);
    expect(within(modale).getByRole("group", { name: "Tenants visés" })).toHaveAttribute("aria-invalid", "true");
  });

  it("retire un avis après confirmation, puis annonce un second retrait refusé", async () => {
    // Arrange
    const plateforme = memoire();
    plateforme.avisArretPlateforme = [AVIS];
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/plateforme/arrets", { session: sessionPlateforme(), plateforme });
    await utilisateur.click(await screen.findByRole("button", { name: /^Retirer l'avis de l'arrêt du / }, { timeout: 5000 }));
    expect(await violations(container)).toEqual([]);

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Retirer l'avis" }));

    // Assert
    expect(await screen.findByRole("row", { name: /Mise à niveau 1 tenant Retiré/ })).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: /^Retirer l'avis de l'arrêt du / })).not.toBeInTheDocument();
  });

  it("refuse un retrait déjà fait ailleurs et oublie l'erreur à la fermeture", async () => {
    // Arrange
    const plateforme = memoire();
    plateforme.avisArretPlateforme = [AVIS];
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/arrets", { session: sessionPlateforme(), plateforme });
    await utilisateur.click(await screen.findByRole("button", { name: /^Retirer l'avis de l'arrêt du / }, { timeout: 5000 }));
    await plateforme.retirerAvisArret("a-9");
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Retirer l'avis" }));
    expect(await screen.findByText("Cet avis est déjà retiré.")).toBeInTheDocument();

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Annuler" }));

    // Assert
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("annonce l'absence d'avis et vise tous les tenants par défaut", async () => {
    // Arrange
    const plateforme = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/arrets", { session: sessionPlateforme(), plateforme });
    expect(await screen.findByText("Aucun avis d'arrêt publié.", {}, { timeout: 5000 })).toBeInTheDocument();
    await utilisateur.click(screen.getByRole("button", { name: "Publier un avis d'arrêt" }));
    const modale = screen.getByRole("dialog");
    await utilisateur.type(within(modale).getByLabelText("Début de l'arrêt"), "2099-12-10T02:00");
    await utilisateur.type(within(modale).getByLabelText("Fin de l'arrêt"), "2099-12-10T04:00");
    await utilisateur.type(within(modale).getByLabelText("Message en français"), "Arrêt");
    await utilisateur.type(within(modale).getByLabelText("Message en anglais"), "Outage");
    await utilisateur.click(within(modale).getByLabelText("Tenants désignés"));
    await utilisateur.click(within(modale).getByLabelText("Tous les tenants"));

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Publier l'avis" }));

    // Assert
    expect(await screen.findByRole("row", { name: /Arrêt Tous les tenants À venir/ })).toBeInTheDocument();
    expect(plateforme.avisArretPlateforme[0]?.tousLesLocataires).toBe(true);
  });

  it("annonce l'échec de la lecture des avis", async () => {
    // Arrange
    const plateforme = memoire();
    plateforme.avisArret = () => Promise.reject(new ErreurApi(500, "commun.erreur-interne"));

    // Act
    rendreRoute("/plateforme/arrets", { session: sessionPlateforme(), plateforme });

    // Assert
    expect(await screen.findByText("Une erreur inattendue s'est produite. Réessayez plus tard.", {}, { timeout: 5000 })).toBeInTheDocument();
  });
});
