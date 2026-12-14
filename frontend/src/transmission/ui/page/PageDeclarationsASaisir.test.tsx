import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import type { Transmission } from "../../domaine/modele/Transmission";
import { violations } from "../../../test/accessibilite";
import { TransmissionMemoire } from "../../../test/TransmissionMemoire";
import { rendreRoute } from "../../../test/rendu";

const CHEMIN = "/surveillance/declarations-a-saisir";
const ATTENTE = { timeout: 5000 };
const TABLEAU = { name: "Déclarations à saisir, de la plus récente à la plus ancienne" };
const EXCEPTIONS = { name: "Déclarations refusées par SI-SPIN, de la plus récente à la plus ancienne" };

const declaration = (id: string, statut: Transmission["statut"], patient: string | null = "p-1"): Transmission => ({ id,
  destination: "SI_SPIN", nature: "CAS", objet: `c-${id}`, patient, statut, tentatives: 0, prochainEssai: "2026-12-13T09:00:00Z",
  motif: null, prepareeLe: "2026-12-13T09:00:00Z" });

function memoire(...file: Transmission[]): TransmissionMemoire {
  const transmissions = new TransmissionMemoire();
  transmissions.file = file;
  return transmissions;
}

describe("PageDeclarationsASaisir", () => {
  it("liste les seules déclarations à saisir avec le lien vers la fiche du patient", async () => {
    // Act
    const { container } = rendreRoute(CHEMIN, { transmission: memoire(declaration("t-1", "A_SAISIR"), declaration("t-2", "TRANSMISE"),
      declaration("t-3", "A_SAISIR", null)) });

    // Assert
    const tableau = await screen.findByRole("table", TABLEAU, ATTENTE);
    expect(within(tableau).getAllByRole("row")).toHaveLength(3);
    expect(within(tableau).getByRole("link", { name: "Ouvrir la fiche du patient" })).toHaveAttribute("href", "/patients/p-1");
    expect(within(tableau).getByText("Patient non précisé : voir le registre des cas")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("marque une déclaration saisie après confirmation dans la modale", async () => {
    // Arrange
    const transmissions = memoire(declaration("t-1", "A_SAISIR"));
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute(CHEMIN, { transmission: transmissions });
    await utilisateur.click(await screen.findByRole("button", { name: "Marquer comme saisie" }, ATTENTE));
    const modale = screen.getByRole("dialog", { name: "Confirmer la saisie dans SI-SPIN" });
    expect(await violations(container)).toEqual([]);

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Marquer comme saisie" }));

    // Assert
    expect(await screen.findByText("Aucune déclaration à saisir.")).toBeInTheDocument();
    expect(transmissions.file[0]?.statut).toBe("SAISIE_MANUELLE");
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("ferme la modale sans rien marquer sur Annuler", async () => {
    // Arrange
    const transmissions = memoire(declaration("t-1", "A_SAISIR"));
    const utilisateur = userEvent.setup();
    rendreRoute(CHEMIN, { transmission: transmissions });
    await utilisateur.click(await screen.findByRole("button", { name: "Marquer comme saisie" }, ATTENTE));

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Annuler" }));

    // Assert
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    expect(transmissions.file[0]?.statut).toBe("A_SAISIR");
  });

  it.each([
    ["déjà transmise", [declaration("t-1", "TRANSMISE")], /elle a peut-être déjà été saisie ou transmise/],
    ["renvoyée au système d'admission", [{ ...declaration("t-1", "A_SAISIR"), destination: "ADMISSION" }], /elle a peut-être déjà été saisie/],
    ["disparue", [], /n'existe pas ou n'est plus accessible/],
  ])("explique dans la modale le refus d'une déclaration %s", async (_cas, apres: Transmission[], message: RegExp) => {
    // Arrange
    const transmissions = memoire(declaration("t-1", "A_SAISIR"));
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute(CHEMIN, { transmission: transmissions });
    await utilisateur.click(await screen.findByRole("button", { name: "Marquer comme saisie" }, ATTENTE));
    transmissions.file = apres;

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Marquer comme saisie" }));

    // Assert
    expect(await within(screen.getByRole("dialog")).findByText(message)).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("montre les déclarations SI-SPIN en exception avec leur motif, sans les renvois au système d'admission", async () => {
    // Act
    const { container } = rendreRoute(CHEMIN, { transmission: memoire({ ...declaration("t-1", "EXCEPTION"), motif: "refus-sans-motif" },
      { ...declaration("t-2", "EXCEPTION"), destination: "ADMISSION" }) });

    // Assert
    const tableau = await screen.findByRole("table", EXCEPTIONS, ATTENTE);
    expect(within(tableau).getAllByRole("row")).toHaveLength(2);
    expect(within(tableau).getByText("Refusée sans motif fourni")).toBeInTheDocument();
    expect(screen.getByText("Aucune déclaration à saisir.")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("marque saisie une déclaration en exception", async () => {
    // Arrange
    const transmissions = memoire(declaration("t-1", "EXCEPTION"));
    const utilisateur = userEvent.setup();
    rendreRoute(CHEMIN, { transmission: transmissions });
    await utilisateur.click(within(await screen.findByRole("table", EXCEPTIONS, ATTENTE)).getByRole("button", { name: "Marquer comme saisie" }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Marquer comme saisie" }));

    // Assert
    expect(await screen.findByText("Aucune déclaration refusée par SI-SPIN.")).toBeInTheDocument();
    expect(transmissions.file[0]?.statut).toBe("SAISIE_MANUELLE");
  });

  it("revient à la dernière page qui existe encore après la saisie du dernier élément d'une page", async () => {
    // Arrange
    const transmissions = memoire(...Array.from({ length: 21 }, (_, rang) => declaration(`t-${String(rang)}`, "A_SAISIR")));
    const utilisateur = userEvent.setup();
    rendreRoute(CHEMIN, { transmission: transmissions });
    const section = await screen.findByRole("region", { name: "À saisir" }, ATTENTE);
    await utilisateur.click(await within(section).findByRole("button", { name: "Page suivante" }, ATTENTE));
    expect(await within(section).findByText("Page 2 sur 2")).toBeInTheDocument();
    await utilisateur.click(within(within(section).getByRole("table")).getByRole("button", { name: "Marquer comme saisie" }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Marquer comme saisie" }));

    // Assert
    expect(await within(section).findByText("Page 1 sur 1")).toBeInTheDocument();
    expect(within(within(section).getByRole("table")).getAllByRole("row")).toHaveLength(21);
  });

  it("signale un refus d'accès", async () => {
    // Arrange
    const refusee = memoire();
    refusee.estRefuse = true;

    // Act
    rendreRoute(CHEMIN, { transmission: refusee });

    // Assert
    await waitFor(() => { expect(screen.getAllByRole("alert")).toHaveLength(2); }, ATTENTE);
  });
});
