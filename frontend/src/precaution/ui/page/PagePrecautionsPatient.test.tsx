import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { violations } from "../../../test/accessibilite";
import { PatientMemoire } from "../../../test/PatientMemoire";
import { PrecautionMemoire } from "../../../test/PrecautionMemoire";
import { rendreRoute } from "../../../test/rendu";
import type { ParametresPrecaution, Precaution } from "../../domaine/modele/Precaution";

const PATIENT = { id: "p-1", nom: "Tremblay", prenom: "Jeanne", dateNaissance: "1985-04-12", etatIdentite: "PROVISOIRE" as const,
  identifiants: [], sexeId: null };
const valeur = (id: string, code: string, libelle: string, estEnVigueur = true) =>
  ({ id, code, libelles: { "fr-CA": libelle }, estEnVigueur });
const PARAMETRES: ParametresPrecaution = { catalogueTypesId: "k-t", catalogueMotifsId: "k-m", catalogueMotifsLeveeId: "k-l",
  catalogues: [], types: [valeur("v-contact", "CONTACT", "Contact"), valeur("v-goutte", "GOUTTE", "Gouttelettes", false)],
  motifs: [valeur("v-colo", "COLO", "Colonisation")], motifsLevee: [valeur("v-nega", "NEGA", "Négativation")] };
const HULL = { id: "i-hull", code: "HULL", nom: "Hôpital de Hull" };
const ACTIVE: Precaution = { id: "pr-1", patientId: "p-1", installationId: "i-hull", typeId: "v-contact", motifId: "v-colo",
  debut: "2026-11-02T09:00:00", levee: null, origine: null };

function memoire(...precautions: Precaution[]): PrecautionMemoire {
  const precaution = new PrecautionMemoire(PARAMETRES, [HULL]);
  precaution.precautions = precautions;
  return precaution;
}

function rendre(precaution: PrecautionMemoire) {
  return rendreRoute("/patients/p-1", { patients: new PatientMemoire([PATIENT]), precaution });
}

function modale(): HTMLElement {
  return screen.getByRole("dialog");
}

describe("PagePrecautionsPatient", () => {
  it("liste les précautions libellées et propose la levée des seules actives", async () => {
    // Act
    const { container } = rendre(memoire(ACTIVE, { ...ACTIVE, id: "pr-2", installationId: "i-autre",
      levee: { fin: "2026-11-04T10:00:00", motifLeveeId: "v-nega" } }));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Précautions" });
    expect(within(tableau).getAllByRole("cell", { name: "CONTACT — Contact" })).toHaveLength(2);
    expect(within(tableau).getByRole("cell", { name: "HULL" })).toBeInTheDocument();
    expect(within(tableau).getByRole("cell", { name: "i-autre" })).toBeInTheDocument();
    expect(within(tableau).getAllByRole("button", { name: "Lever CONTACT — Contact" })).toHaveLength(1);
    expect(within(tableau).getByText(/Levée le .* \(NEGA — Négativation\)/)).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("montre sous une précaution reprise ses notes et son prélèvement d'origine (ST-54, CA-4)", async () => {
    // Act
    const { container } = rendre(memoire({ ...ACTIVE, origine: { notes: "Isolement prolongé", prelevementLe: "2025-03-10",
      resultat: "POSITIF" } }));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Précautions" });
    expect(within(tableau).getByText("Origine (système maison)")).toBeInTheDocument();
    expect(within(tableau).getByText("2025-03-10 — POSITIF")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("indique l'absence de précaution", async () => {
    // Act
    rendre(memoire());

    // Assert
    expect(await screen.findByText("Aucune précaution visible pour ce patient.")).toBeInTheDocument();
  });

  it("déclare une précaution avec les seules valeurs en vigueur", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const precaution = memoire();
    const { container } = rendre(precaution);
    await utilisateur.click(await screen.findByRole("button", { name: "Déclarer une précaution" }));
    expect(within(modale()).queryByRole("option", { name: "GOUTTE — Gouttelettes" })).not.toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
    await utilisateur.selectOptions(within(modale()).getByLabelText("Installation"), "HULL — Hôpital de Hull");
    await utilisateur.selectOptions(within(modale()).getByLabelText("Type de précaution"), "CONTACT — Contact");
    await utilisateur.selectOptions(within(modale()).getByLabelText("Motif"), "COLO — Colonisation");
    await utilisateur.type(within(modale()).getByLabelText("Début"), "2026-11-02T09:00");

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Enregistrer la précaution" }));

    // Assert
    await waitFor(() => { expect(screen.queryByRole("dialog")).not.toBeInTheDocument(); });
    expect(precaution.precautions).toEqual([{ id: "p-1", patientId: "p-1", installationId: "i-hull", typeId: "v-contact", motifId: "v-colo",
      debut: "2026-11-02T09:00", levee: null, origine: null }]);
    expect(await screen.findByRole("button", { name: "Lever CONTACT — Contact" })).toBeInTheDocument();
  });

  it("explique chaque champ manquant de la déclaration", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendre(memoire());
    await utilisateur.click(await screen.findByRole("button", { name: "Déclarer une précaution" }));

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Enregistrer la précaution" }));

    // Assert
    expect(await within(modale()).findByText("Choisissez l'installation.")).toBeInTheDocument();
    expect(within(modale()).getByLabelText("Début")).toHaveAccessibleDescription("Indiquez le début de la précaution.");
    expect(within(modale()).getByLabelText("Type de précaution")).toHaveAttribute("aria-invalid", "true");
    expect(await violations(container)).toEqual([]);
  });

  it("lève une précaution avec son motif", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const precaution = memoire(ACTIVE);
    rendre(precaution);
    await utilisateur.click(await screen.findByRole("button", { name: "Lever CONTACT — Contact" }));
    await utilisateur.type(within(modale()).getByLabelText("Fin"), "2026-11-05T10:00");
    await utilisateur.selectOptions(within(modale()).getByLabelText("Motif de levée"), "NEGA — Négativation");

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Lever la précaution" }));

    // Assert
    await waitFor(() => { expect(precaution.precautions[0]?.levee).toEqual({ fin: "2026-11-05T10:00", motifLeveeId: "v-nega" }); });
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("exige le motif de levée (CA-2)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendre(memoire(ACTIVE));
    await utilisateur.click(await screen.findByRole("button", { name: "Lever CONTACT — Contact" }));

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Lever la précaution" }));

    // Assert
    expect(await within(modale()).findByText("Choisissez le motif de levée.")).toBeInTheDocument();
    expect(within(modale()).getByLabelText("Motif de levée")).toHaveAttribute("aria-invalid", "true");
    expect(await violations(container)).toEqual([]);
  });

  it("pagine les précautions", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendre(memoire(ACTIVE, { ...ACTIVE, id: "pr-2" }, { ...ACTIVE, id: "pr-3", typeId: "v-retire" }));
    await screen.findByRole("table", { name: "Précautions" });

    // Act
    await utilisateur.click(screen.getByRole("button", { name: /suivante/i }));

    // Assert
    expect(await screen.findByRole("cell", { name: "v-retire" })).toBeInTheDocument();
  });

  it("annonce un refus de lecture des paramètres et des précautions", async () => {
    // Arrange
    const precaution = memoire();
    precaution.lireParametres = () => Promise.reject(new ErreurApi(403, "commun.securite.acces-refuse"));

    // Act
    rendre(precaution);

    // Assert
    const section = await screen.findByRole("region", { name: "Précautions" });
    expect(await within(section).findByRole("alert")).toHaveTextContent("Vous n'avez pas la permission pour cette action.");
  });

  it("annonce un refus de lecture de la liste", async () => {
    // Arrange
    const precaution = memoire();
    precaution.lister = () => Promise.reject(new ErreurApi(403, "commun.securite.acces-refuse"));

    // Act
    rendre(precaution);

    // Assert
    const section = await screen.findByRole("region", { name: "Précautions" });
    expect(await within(section).findByRole("alert")).toBeInTheDocument();
  });

  it("annonce un refus de la déclaration par le serveur", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const precaution = memoire();
    precaution.declarer = () => Promise.reject(new ErreurApi(404, "precaution.patient-introuvable"));
    rendre(precaution);
    await utilisateur.click(await screen.findByRole("button", { name: "Déclarer une précaution" }));

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Enregistrer la précaution" }));

    // Assert
    expect(await within(modale()).findByRole("alert")).toHaveTextContent("Patient introuvable.");
  });
});

describe("PagePrecautionsPatient — vue consolidée (ST-38 b)", () => {
  it("mentionne le dossier d'origine d'une précaution venue d'un dossier absorbé et ne propose pas sa levée", async () => {
    // Act
    const { container } = rendre(memoire(ACTIVE, { ...ACTIVE, id: "pr-2", patientId: "p-2" }));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Précautions" });
    expect(within(tableau).getByText(/Dossier d'origine : P-2 \(dossier absorbé\)\./)).toBeInTheDocument();
    expect(within(tableau).getByRole("link", { name: "Ouvrir le dossier d'origine P-2" })).toHaveAttribute("href", "/patients/p-2");
    expect(within(tableau).getAllByRole("button", { name: "Lever CONTACT — Contact" })).toHaveLength(1);
    expect(within(tableau).getByText("Se modifie depuis le dossier d'origine")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });
});
