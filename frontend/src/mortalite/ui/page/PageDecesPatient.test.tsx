import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { violations } from "../../../test/accessibilite";
import { ConfigurationMemoire } from "../../../test/ConfigurationMemoire";
import { MortaliteMemoire, ORIGINE_SAISIE } from "../../../test/MortaliteMemoire";
import { PatientMemoire } from "../../../test/PatientMemoire";
import { rendreRoute } from "../../../test/rendu";

const PATIENT = { id: "p-1", nom: "Tremblay", prenom: "Jeanne", dateNaissance: "1945-04-12", etatIdentite: "PROVISOIRE" as const,
  identifiants: [], sexeId: null };
const DECES = { id: "d-1", patientId: "p-1", installationId: "i-hull", date: "2026-10-20", cause: "Choc septique", imputabilite: "ATTRIBUABLE",
  declarePar: "conseillere", declareLe: "2026-10-21T08:00:00Z", origine: ORIGINE_SAISIE, retire: false };
/** ST-34 : décès reçu de l'ADT, sans cause, dont la date a remplacé une date saisie. */
const RECU = { ...DECES, cause: null, imputabilite: "INDETERMINEE", declarePar: "hl7:CLINIBASE",
  origine: { date: "INTERFACE", cause: null, dateSaisieRemplacee: "2026-10-19", modifiePar: "hl7:CLINIBASE",
    modifieLe: "2026-10-22T08:00:00Z" } } as const;

function memoire(): MortaliteMemoire {
  const mortalite = new MortaliteMemoire();
  mortalite.installations = [{ id: "i-hull", code: "HULL", nom: "Hôpital de Hull" }];
  return mortalite;
}

function rendre(mortalite: MortaliteMemoire, configuration = new ConfigurationMemoire()) {
  return rendreRoute("/patients/p-1", { patients: new PatientMemoire([PATIENT]), mortalite, configuration });
}

function section() {
  return screen.findByRole("region", { name: "Décès" });
}

async function ouvrirDeclaration(mortalite: MortaliteMemoire) {
  const utilisateur = userEvent.setup();
  rendre(mortalite);
  await utilisateur.click(await within(await section()).findByRole("button", { name: "Déclarer le décès" }));
  return { utilisateur, modale: screen.getByRole("dialog", { name: "Déclarer le décès" }) };
}

describe("PageDecesPatient (ST-22, CA-1, CA-6)", () => {
  it("annonce l'absence de décès et propose la déclaration, sans violation", async () => {
    // Act
    const { container } = rendre(memoire());

    // Assert
    expect(await within(await section()).findByText("Aucun décès déclaré.")).toBeInTheDocument();
    expect(within(await section()).getByRole("button", { name: "Déclarer le décès" })).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("affiche le décès actif : date, installation, cause, imputabilité et déclaration", async () => {
    // Arrange
    const mortalite = memoire();
    mortalite.deces.set("p-1", DECES);

    // Act
    rendre(mortalite);

    // Assert
    const region = await section();
    expect(await within(region).findByText("2026-10-20")).toBeInTheDocument();
    expect(within(region).getByText("HULL — Hôpital de Hull")).toBeInTheDocument();
    expect(within(region).getByText("Choc septique")).toBeInTheDocument();
    expect(within(region).getByText("Attribuable à l'infection")).toBeInTheDocument();
    expect(within(region).getByText(/^conseillere, le /)).toBeInTheDocument();
    expect(within(region).queryByRole("button", { name: "Déclarer le décès" })).not.toBeInTheDocument();
  });

  it("dit la provenance d'un décès reçu de l'ADT : date remplacée, cause à compléter, système d'admission (ST-34), sans violation", async () => {
    // Arrange
    const mortalite = memoire();
    mortalite.deces.set("p-1", { ...RECU, retire: false });

    // Act
    const { container } = rendre(mortalite);

    // Assert
    const region = await section();
    expect(await within(region).findByText("Reçue du système d'admission (ADT)")).toBeInTheDocument();
    expect(within(region).getByText("2026-10-19")).toBeInTheDocument();
    expect(within(region).getByText("À compléter")).toBeInTheDocument();
    expect(within(region).queryByText("Provenance de la cause")).not.toBeInTheDocument();
    expect(within(region).getAllByText(/^Système d'admission CLINIBASE, le /)).toHaveLength(2);
    expect(await violations(container)).toEqual([]);
  });

  it("complète la cause et l'imputabilité d'un décès reçu, la date reste (ST-34, R-8), sans violation", async () => {
    // Arrange
    const mortalite = memoire();
    mortalite.deces.set("p-1", { ...RECU, retire: false });
    const utilisateur = userEvent.setup();
    rendre(mortalite);
    await utilisateur.click(await within(await section()).findByRole("button", { name: "Compléter la cause et l'imputabilité" }));
    const modale = screen.getByRole("dialog", { name: "Compléter le décès" });
    expect(within(modale).getByText(/La date du décès \(2026-10-20\) ne change pas/)).toBeInTheDocument();
    expect(within(modale).getByLabelText("Imputabilité")).toHaveValue("INDETERMINEE");
    expect(await violations(modale)).toEqual([]);
    await utilisateur.type(within(modale).getByLabelText("Cause du décès"), " Pneumonie ");
    await utilisateur.selectOptions(within(modale).getByLabelText("Imputabilité"), "ATTRIBUABLE");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer le complément" }));

    // Assert
    expect(await within(await section()).findByText("Pneumonie")).toBeInTheDocument();
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    expect(mortalite.deces.get("p-1")).toMatchObject({ cause: "Pneumonie", imputabilite: "ATTRIBUABLE", date: "2026-10-20" });
    expect(within(await section()).getByText("Saisie dans la fiche")).toBeInTheDocument();
  });

  it("préremplit la cause saisie et signale un complément refusé sur son champ (ST-34)", async () => {
    // Arrange
    const mortalite = memoire();
    mortalite.deces.set("p-1", DECES);
    const utilisateur = userEvent.setup();
    rendre(mortalite);
    await utilisateur.click(await within(await section()).findByRole("button", { name: "Compléter la cause et l'imputabilité" }));
    const modale = screen.getByRole("dialog", { name: "Compléter le décès" });
    expect(within(modale).getByLabelText("Cause du décès")).toHaveValue("Choc septique");
    await utilisateur.clear(within(modale).getByLabelText("Cause du décès"));

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer le complément" }));

    // Assert
    expect(await within(modale).findByText("Saisissez la cause du décès.")).toBeInTheDocument();
    expect(within(modale).getByLabelText("Cause du décès")).toHaveAttribute("aria-invalid", "true");
    expect(await violations(modale)).toEqual([]);
  });

  it("rend l'identifiant d'une installation et le code d'une imputabilité inconnues", async () => {
    // Arrange
    const mortalite = memoire();
    mortalite.deces.set("p-1", { ...DECES, installationId: "i-autre", imputabilite: "AUTRE" });

    // Act
    rendre(mortalite);

    // Assert
    const region = await section();
    expect(await within(region).findByText("i-autre")).toBeInTheDocument();
    expect(within(region).getByText("AUTRE")).toBeInTheDocument();
  });

  it("ne propose ni déclaration ni retrait sans la permission mortalite.declarer", async () => {
    // Arrange
    const configuration = new ConfigurationMemoire();
    configuration.permissions = ["patient.lire", "mortalite.lire"];
    const mortalite = memoire();

    // Act
    rendre(mortalite, configuration);

    // Assert
    expect(await within(await section()).findByText("Aucun décès déclaré.")).toBeInTheDocument();
    expect(within(await section()).queryByRole("button")).not.toBeInTheDocument();
  });

  it("déclare le décès dans une modale, imputabilité « indéterminée » par défaut", async () => {
    // Arrange
    const mortalite = memoire();
    const { utilisateur, modale } = await ouvrirDeclaration(mortalite);
    expect(within(modale).getByLabelText("Imputabilité")).toHaveValue("INDETERMINEE");
    expect(within(modale).getByLabelText("Cause du décès")).toHaveAttribute("maxlength", "250");
    await utilisateur.selectOptions(within(modale).getByLabelText("Installation"), "i-hull");
    await utilisateur.type(within(modale).getByLabelText("Date du décès"), "2026-10-20");
    await utilisateur.type(within(modale).getByLabelText("Cause du décès"), "  Choc septique ");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer le décès" }));

    // Assert
    expect(await within(await section()).findByText("Indéterminée")).toBeInTheDocument();
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    expect(mortalite.deces.get("p-1")).toMatchObject({ installationId: "i-hull", date: "2026-10-20", cause: "Choc septique",
      imputabilite: "INDETERMINEE" });
  });

  it("signale chaque champ refusé sur son champ, sans violation", async () => {
    // Arrange
    const { utilisateur, modale } = await ouvrirDeclaration(memoire());

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer le décès" }));

    // Assert
    expect(await within(modale).findByText("Choisissez l'installation du décès.")).toBeInTheDocument();
    expect(within(modale).getByText("Saisissez la date du décès.")).toBeInTheDocument();
    expect(within(modale).getByText("Saisissez la cause du décès.")).toBeInTheDocument();
    expect(within(modale).getByLabelText("Cause du décès")).toHaveAttribute("aria-invalid", "true");
    expect(await violations(modale)).toEqual([]);
  });

  it("explique le refus d'un second décès actif (409)", async () => {
    // Arrange
    const mortalite = memoire();
    const { utilisateur, modale } = await ouvrirDeclaration(mortalite);
    mortalite.deces.set("p-1", DECES);
    await utilisateur.selectOptions(within(modale).getByLabelText("Installation"), "i-hull");
    await utilisateur.type(within(modale).getByLabelText("Date du décès"), "2026-10-20");
    await utilisateur.type(within(modale).getByLabelText("Cause du décès"), "Choc");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer le décès" }));

    // Assert
    expect(await within(modale).findByRole("alert")).toHaveTextContent(
      "Ce patient a déjà un décès déclaré ; retirez la déclaration erronée avant d'en saisir une autre.");
  });

  it("retire la déclaration après confirmation, puis propose une nouvelle déclaration", async () => {
    // Arrange
    const mortalite = memoire();
    mortalite.deces.set("p-1", DECES);
    const utilisateur = userEvent.setup();
    rendre(mortalite);
    await utilisateur.click(await within(await section()).findByRole("button", { name: "Retirer la déclaration" }));
    const modale = screen.getByRole("dialog", { name: "Retirer la déclaration de décès" });

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Confirmer le retrait" }));

    // Assert
    expect(await within(await section()).findByRole("button", { name: "Déclarer le décès" })).toBeInTheDocument();
    expect(mortalite.deces.get("p-1")?.retire).toBe(true);
  });

  it("explique un retrait refusé (déjà retiré)", async () => {
    // Arrange
    const mortalite = memoire();
    mortalite.deces.set("p-1", DECES);
    const utilisateur = userEvent.setup();
    rendre(mortalite);
    await utilisateur.click(await within(await section()).findByRole("button", { name: "Retirer la déclaration" }));
    const modale = screen.getByRole("dialog", { name: "Retirer la déclaration de décès" });
    mortalite.deces.set("p-1", { ...DECES, retire: true });

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Confirmer le retrait" }));

    // Assert
    expect(await within(modale).findByRole("alert")).toHaveTextContent("Cette déclaration de décès est déjà retirée.");
  });

  it("ferme la modale de déclaration sans rien enregistrer", async () => {
    // Arrange
    const mortalite = memoire();
    const { utilisateur, modale } = await ouvrirDeclaration(mortalite);

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Fermer" }));

    // Assert
    await waitFor(() => { expect(screen.queryByRole("dialog")).not.toBeInTheDocument(); });
    expect(mortalite.deces.size).toBe(0);
  });

  it("signale l'échec de lecture du décès", async () => {
    // Arrange
    const mortalite = memoire();
    vi.spyOn(mortalite, "lireDeces").mockRejectedValue(new Error("indisponible"));

    // Act
    rendre(mortalite);

    // Assert
    expect(await within(await section()).findByRole("alert")).toBeInTheDocument();
  });
});

describe("PageDecesPatient — vue consolidée (ST-38 b)", () => {
  it("présente le décès d'un dossier absorbé avec sa mention, sans action de complément ni de retrait", async () => {
    // Arrange
    const mortalite = memoire();
    mortalite.deces.set("p-1", { ...DECES, patientId: "p-2" });

    // Act
    const { container } = rendre(mortalite);

    // Assert
    const region = await section();
    expect(await within(region).findByRole("link", { name: "Ouvrir le dossier d'origine P-2" })).toHaveAttribute("href", "/patients/p-2");
    expect(within(region).getByText("Se modifie depuis le dossier d'origine")).toBeInTheDocument();
    expect(within(region).queryByRole("button")).not.toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });
});
