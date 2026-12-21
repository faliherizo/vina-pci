import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import type { Transmission } from "../../domaine/modele/Transmission";
import { violations } from "../../../test/accessibilite";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { TransmissionMemoire } from "../../../test/TransmissionMemoire";
import { rendreRoute } from "../../../test/rendu";

const CHEMIN = "/administration/transmissions";
const ATTENTE = { timeout: 5000 };
const valeur = (id: string, libelle: string, estEnVigueur = true) => ({ id, code: id.toUpperCase(), libelles: { "fr-CA": libelle }, estEnVigueur });

const transmission = (rang: number): Transmission => ({ id: `t-${String(rang)}`, destination: "SI_SPIN", nature: "CAS", objet: `c-${String(rang)}`,
  patient: null, statut: rang === 1 ? "EXCEPTION" : "EN_ATTENTE", tentatives: rang === 1 ? 3 : 0, prochainEssai: "2026-11-12T21:00:00Z",
  motif: rang === 1 ? "programme-inconnu" : "destination-non-configuree", prepareeLe: "2026-11-12T20:00:00Z" });
const transmise: Transmission = { ...transmission(3), id: "t-transmise", statut: "TRANSMISE", tentatives: 1, motif: null };

function memoire(): TransmissionMemoire {
  const transmissions = new TransmissionMemoire();
  transmissions.referentiel = { etats: [valeur("e1", "Confirmé"), valeur("e2", "Retiré", false)],
    programmes: [valeur("p1", "SARM"), valeur("p2", "ERV"), valeur("p3", "Ancien", false)] };
  transmissions.designation = { etatDeclencheur: "e1", programmes: ["p1"], portagesVersAdmission: false, declarationsManuelles: false };
  transmissions.file = Array.from({ length: 21 }, (_valeur, indice) => transmission(21 - indice));
  return transmissions;
}

describe("PageTransmissions", () => {
  it("affiche le déclencheur désigné et la file paginée", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute(CHEMIN, { transmission: memoire() });
    await screen.findByRole("table", { name: "Transmissions, de la plus récente à la plus ancienne" }, ATTENTE);

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Page suivante" }));

    // Assert
    expect(await screen.findByRole("cell", { name: "programme-inconnu" })).toBeInTheDocument();
    expect(screen.getByLabelText("État déclencheur")).toHaveValue("e1");
    expect(screen.getByRole("checkbox", { name: "P1 — SARM" })).toBeChecked();
    expect(screen.queryByRole("option", { name: "E2 — Retiré" })).not.toBeInTheDocument();
    expect(screen.queryByRole("checkbox", { name: "P3 — Ancien" })).not.toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("traduit le statut et le motif d'une transmission en attente", async () => {
    // Arrange
    const transmissions = memoire();
    transmissions.file = [transmission(2)];

    // Act
    rendreRoute(CHEMIN, { transmission: transmissions });

    // Assert
    const ligne = await screen.findByRole("row", { name: /Destination non configurée/ }, ATTENTE);
    expect(within(ligne).getByRole("cell", { name: "En attente" })).toBeInTheDocument();
    expect(within(ligne).getByRole("cell", { name: "SI-SPIN (surveillance provinciale)" })).toBeInTheDocument();
  });

  it("enregistre l'état et les programmes cochés", async () => {
    // Arrange
    const transmissions = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute(CHEMIN, { transmission: transmissions });
    await utilisateur.click(await screen.findByRole("checkbox", { name: "P2 — ERV" }, ATTENTE));
    await utilisateur.click(screen.getByRole("checkbox", { name: "P1 — SARM" }));

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Enregistrer le déclencheur" }));

    // Assert
    expect(await screen.findByText("Déclencheur enregistré.")).toBeInTheDocument();
    expect(transmissions.designation).toEqual({ etatDeclencheur: "e1", programmes: ["p2"], portagesVersAdmission: false, declarationsManuelles: false });
  });

  it("active le renvoi du statut de porteur au système d'admission (ST-28)", async () => {
    // Arrange
    const transmissions = memoire();
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute(CHEMIN, { transmission: transmissions });
    const caseAdmission = await screen.findByRole("checkbox", { name: "Renvoyer le statut de porteur au système d'admission" }, ATTENTE);
    await utilisateur.click(caseAdmission);

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Enregistrer le déclencheur" }));

    // Assert
    expect(await screen.findByText("Déclencheur enregistré.")).toBeInTheDocument();
    expect(transmissions.designation.portagesVersAdmission).toBe(true);
    expect(caseAdmission).toHaveAccessibleDescription(/numéro de dossier/);
    expect(await violations(container)).toEqual([]);
  });

  it("nomme la nature et la destination d'un renvoi de portage (ST-28)", async () => {
    // Arrange
    const transmissions = memoire();
    transmissions.file = [{ ...transmission(1), destination: "ADMISSION", nature: "PORTAGE", objet: "po-1",
      motif: "transmission.donnees-patient-incompletes" }];

    // Act
    rendreRoute(CHEMIN, { transmission: transmissions });

    // Assert
    const ligne = await screen.findByRole("row", { name: /Système d'admission Statut de porteur/ }, ATTENTE);
    expect(ligne).toHaveTextContent("Données du patient incomplètes");
  });

  it("retire le déclencheur quand aucun état n'est choisi", async () => {
    // Arrange
    const transmissions = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute(CHEMIN, { transmission: transmissions });
    await utilisateur.selectOptions(await screen.findByLabelText("État déclencheur", {}, ATTENTE), "Aucun — rien n'est transmis");

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Enregistrer le déclencheur" }));

    // Assert
    expect(await screen.findByText("Déclencheur enregistré.")).toBeInTheDocument();
    expect(transmissions.designation.etatDeclencheur).toBeNull();
  });

  it("active la saisie manuelle des déclarations SI-SPIN (ST-76)", async () => {
    // Arrange
    const transmissions = memoire();
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute(CHEMIN, { transmission: transmissions });
    const caseManuelle = await screen.findByRole("checkbox", { name: "Saisir à la main les déclarations SI-SPIN" }, ATTENTE);
    await utilisateur.click(caseManuelle);

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Enregistrer le déclencheur" }));

    // Assert
    expect(await screen.findByText("Déclencheur enregistré.")).toBeInTheDocument();
    expect(transmissions.designation.declarationsManuelles).toBe(true);
    expect(caseManuelle).toHaveAccessibleDescription(/jamais envoyée/);
    expect(await violations(container)).toEqual([]);
  });

  it("garde proposée une valeur retirée mais encore désignée", async () => {
    // Arrange
    const transmissions = memoire();
    transmissions.designation = { etatDeclencheur: "e2", programmes: ["p3"], portagesVersAdmission: false, declarationsManuelles: false };

    // Act
    rendreRoute(CHEMIN, { transmission: transmissions });

    // Assert
    expect(await screen.findByRole("checkbox", { name: "P3 — Ancien" }, ATTENTE)).toBeChecked();
    expect(screen.getByLabelText("État déclencheur")).toHaveValue("e2");
  });

  it("signale sous leur champ un état et un programme refusés par le serveur", async () => {
    // Arrange
    const transmissions = memoire();
    transmissions.referentiel = { etats: [valeur("e9", "Inconnu du serveur")], programmes: [valeur("p9", "Programme inconnu")] };
    transmissions.designation = { etatDeclencheur: null, programmes: ["p9"], portagesVersAdmission: false, declarationsManuelles: false };
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute(CHEMIN, { transmission: transmissions });
    await utilisateur.selectOptions(await screen.findByLabelText("État déclencheur", {}, ATTENTE), "E9 — Inconnu du serveur");
    transmissions.referentiel = { etats: [], programmes: [] };

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Enregistrer le déclencheur" }));

    // Assert
    expect(await screen.findAllByText("Choisissez des valeurs proposées par les catalogues du tenant.")).toHaveLength(2);
    expect(screen.getByRole("group", { name: "Programmes déclarables" })).toHaveAccessibleDescription(
      "Choisissez des valeurs proposées par les catalogues du tenant.");
    expect(await violations(container)).toEqual([]);
  });

  it("affiche sans prochain essai ni motif une transmission acceptée", async () => {
    // Arrange
    const transmissions = memoire();
    transmissions.file = [transmise];

    // Act
    rendreRoute(CHEMIN, { transmission: transmissions });

    // Assert
    const ligne = await screen.findByRole("row", { name: /Transmise/ }, ATTENTE);
    expect(within(ligne).getAllByRole("cell", { name: "—" })).toHaveLength(2);
  });

  it("indique l'absence de programme déclarable", async () => {
    // Arrange
    const transmissions = memoire();
    transmissions.referentiel = { etats: [], programmes: [] };

    // Act
    rendreRoute(CHEMIN, { transmission: transmissions });

    // Assert
    expect(await screen.findByText("Aucun programme : désignez d'abord le catalogue des programmes en surveillance.", {}, ATTENTE))
      .toBeInTheDocument();
  });

  it("montre une file vide", async () => {
    // Arrange
    const transmissions = memoire();
    transmissions.file = [];

    // Act
    rendreRoute(CHEMIN, { transmission: transmissions });

    // Assert
    expect(await screen.findByText("Aucune transmission préparée.", {}, ATTENTE)).toBeInTheDocument();
  });

  it("signale un accès refusé", async () => {
    // Arrange
    const transmissions = memoire();
    transmissions.estRefuse = true;

    // Act
    rendreRoute(CHEMIN, { transmission: transmissions });

    // Assert
    expect(await screen.findAllByText("Vous n'avez pas la permission pour cette action.", {}, ATTENTE)).toHaveLength(2);
  });

  it("présente la page et annonce le chargement tant que le référentiel n'est pas lu", async () => {
    // Arrange
    const transmissions = memoire();
    transmissions.lireReferentiel = () => new Promise(() => undefined);

    // Act
    rendreRoute(CHEMIN, { transmission: transmissions });

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Transmissions externes" }, ATTENTE)).toBeInTheDocument();
    expect(screen.getByText(/préparés pour la surveillance provinciale \(SI-SPIN\)/)).toBeInTheDocument();
    await screen.findByRole("table", { name: "Transmissions, de la plus récente à la plus ancienne" }, ATTENTE);
    expect(screen.getByText("Chargement…")).toBeInTheDocument();
    expect(screen.queryByLabelText("État déclencheur")).not.toBeInTheDocument();
  });

  it("attend aussi la désignation avant de proposer le déclencheur", async () => {
    // Arrange
    const transmissions = memoire();
    transmissions.lireDesignation = () => new Promise(() => undefined);

    // Act
    rendreRoute(CHEMIN, { transmission: transmissions });

    // Assert
    await screen.findByRole("table", { name: "Transmissions, de la plus récente à la plus ancienne" }, ATTENTE);
    expect(screen.getByText("Chargement…")).toBeInTheDocument();
    expect(screen.queryByLabelText("État déclencheur")).not.toBeInTheDocument();
  });

  it("remplace le chargement par l'erreur d'un référentiel illisible, sans déclencheur", async () => {
    // Arrange
    const transmissions = memoire();
    transmissions.lireReferentiel = () => Promise.reject(new ErreurApi(403, "commun.securite.acces-refuse"));

    // Act
    rendreRoute(CHEMIN, { transmission: transmissions });

    // Assert
    expect(await screen.findByText("Vous n'avez pas la permission pour cette action.", {}, ATTENTE)).toBeInTheDocument();
    await screen.findByRole("table", { name: "Transmissions, de la plus récente à la plus ancienne" }, ATTENTE);
    expect(screen.queryByText("Chargement…")).not.toBeInTheDocument();
    expect(screen.queryByLabelText("État déclencheur")).not.toBeInTheDocument();
  });
});
