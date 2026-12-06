import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { rendreRoute } from "../../../test/rendu";
import { SurveillanceMemoire } from "../../../test/SurveillanceMemoire";
import type { Cas, ParametresSurveillance } from "../../domaine/modele/Surveillance";

const valeur = (id: string, code: string, estEnVigueur = true) => ({ id, code, libelles: { "fr-CA": code }, estEnVigueur });
const PARAMETRES: ParametresSurveillance = { catalogueProgrammesId: "k-p", catalogues: [], organismes: [], specimens: [],
  programmes: [valeur("g-gastro", "GASTRO")], etats: [valeur("e-av", "A-VALIDER"), valeur("e-conf", "CONFIRME"),
    valeur("e-excl", "EXCLU")], motifs: [valeur("m-crit", "CRITERES"), valeur("m-vieux", "VIEUX", false)],
  workflow: { catalogueEtatsId: "k-e", catalogueMotifsId: "k-m", etatInitialId: "e-av",
    transitions: [{ departId: "e-av", arriveeId: "e-conf" }, { departId: "e-av", arriveeId: "e-excl" }] } };
const DETECTE: Cas = { id: "c-1", patientId: "p-1", programmeId: "g-gastro", installationId: "i-hull", debut: "2026-03-01",
  signaleLe: "2026-03-02T13:00:00Z", origine: { nature: "detection", numeroVersion: 2 }, etatId: null, version: 0, acquisition: "INDETERMINEE" };
const OUVRIR = "Ouvrir le cas GASTRO — GASTRO du 2026-03-01";

function memoire(parametres: ParametresSurveillance, ...cas: Cas[]): SurveillanceMemoire {
  const surveillance = new SurveillanceMemoire(parametres);
  surveillance.cas = cas;
  surveillance.installations = [{ id: "i-hull", code: "HULL", nom: "Hôpital de Hull" }];
  return surveillance;
}

async function ouvrir(surveillance: SurveillanceMemoire) {
  const utilisateur = userEvent.setup();
  const rendu = rendreRoute("/surveillance/cas", { surveillance });
  await utilisateur.click(await screen.findByRole("button", { name: OUVRIR }));
  return { utilisateur, ...rendu };
}

describe("PageRegistreCas", () => {
  it("liste les cas libellés dans l'état initial avec un lien vers la fiche", async () => {
    // Act
    const { container } = rendreRoute("/surveillance/cas", { surveillance: memoire(PARAMETRES, DETECTE,
      { ...DETECTE, id: "c-2", installationId: null, origine: { nature: "declaration", auteur: "conseillere-1" }, etatId: "e-excl" }) });

    // Assert
    const tableau = await screen.findByRole("table", { name: "Registre des cas" });
    expect(within(tableau).getByRole("cell", { name: "HULL" })).toBeInTheDocument();
    expect(within(tableau).getByRole("cell", { name: "Hors séjour" })).toBeInTheDocument();
    expect(within(tableau).getByRole("cell", { name: "Détecté (version 2)" })).toBeInTheDocument();
    expect(within(tableau).getByRole("cell", { name: "Déclaré par conseillere-1" })).toBeInTheDocument();
    expect(within(tableau).getByRole("cell", { name: "A-VALIDER — A-VALIDER" })).toBeInTheDocument();
    expect(within(tableau).getByRole("cell", { name: "EXCLU — EXCLU" })).toBeInTheDocument();
    expect(within(tableau).getAllByRole("link", { name: "Fiche du patient" })[0]).toHaveAttribute("href", "/patients/p-1");
    expect(await violations(container)).toEqual([]);
  });

  it("libelle un cas repris par son système source (ST-49, ADR 0053)", async () => {
    // Act
    const { container } = rendreRoute("/surveillance/cas", { surveillance: memoire(PARAMETRES,
      { ...DETECTE, id: "c-3", origine: { nature: "reprise", systeme: "SPI", pilote: "pilote-1" }, etatId: "e-excl" }) });

    // Assert
    const tableau = await screen.findByRole("table", { name: "Registre des cas" });
    expect(within(tableau).getByRole("cell", { name: "Repris de SPI" })).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("affiche l'acquisition et filtre le registre par acquisition", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/surveillance/cas", { surveillance: memoire(PARAMETRES, DETECTE,
      { ...DETECTE, id: "c-2", acquisition: "NOSOCOMIALE" }) });
    await screen.findByRole("table", { name: "Registre des cas" });

    // Act
    await utilisateur.selectOptions(screen.getByLabelText("Filtrer par acquisition"), "NOSOCOMIALE");

    // Assert
    await waitFor(() => expect(within(screen.getByRole("table", { name: "Registre des cas" })).getAllByRole("row")).toHaveLength(2));
    expect(screen.getByRole("cell", { name: "Nosocomiale" })).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("garde le filtre visible quand aucun cas ne correspond, et revient à toutes les acquisitions", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/surveillance/cas", { surveillance: memoire(PARAMETRES, DETECTE) });
    const filtre = await screen.findByLabelText("Filtrer par acquisition");
    await utilisateur.selectOptions(filtre, "COMMUNAUTAIRE");
    await screen.findByText("Aucun cas.");

    // Act
    await utilisateur.selectOptions(screen.getByLabelText("Filtrer par acquisition"), "");

    // Assert
    expect(await screen.findByRole("cell", { name: "Indéterminée" })).toBeInTheDocument();
  });

  it("indique un registre vide et un état non configuré", async () => {
    // Act
    rendreRoute("/surveillance/cas", { surveillance: memoire(PARAMETRES) });

    // Assert
    expect(await screen.findByText("Aucun cas.")).toBeInTheDocument();
  });

  it("confirme un cas avec un motif en vigueur et trace la décision", async () => {
    // Arrange
    const surveillance = memoire(PARAMETRES, DETECTE);
    const { utilisateur, container } = await ouvrir(surveillance);
    const modale = await screen.findByRole("dialog");
    await within(modale).findByText("État actuel : A-VALIDER — A-VALIDER");
    expect(within(modale).queryByRole("option", { name: "VIEUX — VIEUX" })).not.toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
    await utilisateur.selectOptions(within(modale).getByLabelText("Décision (état d'arrivée)"), "e-conf");
    await utilisateur.selectOptions(within(modale).getByLabelText("Motif"), "m-crit");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer la décision" }));

    // Assert
    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(surveillance.cas[0]).toMatchObject({ etatId: "e-conf", version: 1 });
    expect(await screen.findByRole("cell", { name: "CONFIRME — CONFIRME" })).toBeInTheDocument();
  });

  it("affiche le refus de chaque champ et l'historique des décisions", async () => {
    // Arrange
    const surveillance = memoire(PARAMETRES, { ...DETECTE, etatId: "e-av", version: 1 });
    surveillance.decisions.set("c-1", [{ id: "d-1", departId: "e-av", arriveeId: "e-excl", motifId: "m-crit", auteur: "conseillere-2",
      decideLe: "2026-03-03T10:00:00Z", numeroVersion: 2 }, { id: "d-2", departId: "e-excl", arriveeId: "e-av", motifId: "m-crit",
      auteur: "conseillere-2", decideLe: "2026-03-04T10:00:00Z", numeroVersion: null }]);
    const { utilisateur } = await ouvrir(surveillance);
    const modale = await screen.findByRole("dialog");

    // Act
    await utilisateur.click(await within(modale).findByRole("button", { name: "Enregistrer la décision" }));

    // Assert
    expect(await within(modale).findByText("Choisissez la décision.")).toBeInTheDocument();
    expect(within(modale).getByText("Choisissez un motif.")).toBeInTheDocument();
    expect(within(modale).getAllByRole("listitem")[0]).toHaveTextContent(
      /A-VALIDER — A-VALIDER → EXCLU — EXCLU — CRITERES — CRITERES, par conseillere-2 .* \(définition version 2\)/);
    expect(within(modale).getAllByRole("listitem")[1]).not.toHaveTextContent("définition version");
  });

  it("n'offre aucune décision sans transition depuis l'état courant", async () => {
    // Act
    await ouvrir(memoire(PARAMETRES, { ...DETECTE, etatId: "e-conf" }));

    // Assert
    expect(await screen.findByText("Aucune décision n'est prévue depuis cet état par le workflow.")).toBeInTheDocument();
    expect(screen.getByText("Aucune décision.")).toBeInTheDocument();
  });

  it("signale un workflow non configuré", async () => {
    // Act
    await ouvrir(memoire({ ...PARAMETRES, workflow: { ...PARAMETRES.workflow, etatInitialId: null } }, DETECTE));

    // Assert
    expect(await screen.findByText(/Le workflow des cas n'est pas configuré : demandez/)).toBeInTheDocument();
    expect(screen.getByText("État actuel : Non configuré")).toBeInTheDocument();
  });

  it("signale un cas devenu introuvable", async () => {
    // Arrange
    const surveillance = memoire(PARAMETRES, DETECTE);
    surveillance.lireCas = () => Promise.reject(new Error("introuvable"));

    // Act
    await ouvrir(surveillance);

    // Assert
    expect(await within(await screen.findByRole("dialog")).findByRole("alert")).toBeInTheDocument();
  });

  it("signale l'échec du chargement des paramètres et du registre", async () => {
    // Arrange
    const surveillance = memoire(PARAMETRES, DETECTE);
    surveillance.listerCas = () => Promise.reject(new Error("panne"));

    // Act
    rendreRoute("/surveillance/cas", { surveillance });

    // Assert
    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });

  it("signale l'échec du chargement des paramètres", async () => {
    // Arrange
    const surveillance = memoire(PARAMETRES);
    surveillance.lireParametres = () => Promise.reject(new Error("panne"));

    // Act
    rendreRoute("/surveillance/cas", { surveillance });

    // Assert
    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });
});
