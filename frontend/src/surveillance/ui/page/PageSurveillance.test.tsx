import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { violations } from "../../../test/accessibilite";
import { rendreRoute } from "../../../test/rendu";
import { SurveillanceMemoire } from "../../../test/SurveillanceMemoire";
import type { Definition, ParametresSurveillance } from "../../domaine/modele/Surveillance";

const CHEMIN = "/administration/surveillance";
const valeur = (id: string, code: string, estEnVigueur = true) => ({ id, code, libelles: { "fr-CA": code }, estEnVigueur });
const PARAMETRES: ParametresSurveillance = {
  catalogueProgrammesId: "k-prog",
  workflow: { catalogueEtatsId: null, catalogueMotifsId: null, etatInitialId: null, transitions: [] },
  etats: [],
  motifs: [],
  catalogues: [{ id: "k-prog", code: "programme", libelles: { "fr-CA": "Programmes" } }],
  programmes: [valeur("p-sarm", "SARM"), valeur("p-ancien", "ANCIEN", false)],
  organismes: [valeur("o-sarm", "MRSA"), valeur("o-erv", "VRE")],
  specimens: [valeur("s-bc", "HEMOC")],
};
const PUBLIEE = { numero: 1, criteres: [], auteur: "a", effetDu: "2026-01-01", approbateur: "b" };
const SARM: Definition = { id: "d-sarm", code: "sarm", libelles: { "fr-CA": "SARM nosocomial" }, programmeId: "p-sarm",
  versions: [PUBLIEE, { ...PUBLIEE, numero: 2, effetDu: null, approbateur: null }] };
const ERV: Definition = { id: "d-erv", code: "erv", libelles: { "fr-CA": "ERV" }, programmeId: "p-inconnu", versions: [] };

function modale(): HTMLElement {
  return screen.getByRole("dialog");
}

function memoire(...definitions: Definition[]): SurveillanceMemoire {
  const surveillance = new SurveillanceMemoire(PARAMETRES);
  surveillance.definitions = definitions;
  return surveillance;
}

async function ouvrir(surveillance: SurveillanceMemoire, bouton: string) {
  const utilisateur = userEvent.setup();
  const rendu = rendreRoute(CHEMIN, { surveillance });
  await utilisateur.click(await screen.findByRole("button", { name: bouton }));
  return { utilisateur, ...rendu };
}

describe("PageSurveillance — acquisition (ST-17)", () => {
  it("fixe le seuil d'acquisition nosocomiale", async () => {
    // Arrange
    const { utilisateur, container } = await ouvrir(memoire(), "Modifier le seuil");
    const modale = screen.getByRole("dialog", { name: "Acquisition des cas" });
    expect(await violations(container)).toEqual([]);
    await utilisateur.type(within(modale).getByLabelText("Seuil d'acquisition nosocomiale (heures après l'admission)"), "48");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer le seuil" }));

    // Assert
    expect(await screen.findByText("Un cas débutant au moins 48 h après l'admission est nosocomial.")).toBeInTheDocument();
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("explique un seuil hors bornes", async () => {
    // Arrange
    const { utilisateur } = await ouvrir(memoire(), "Modifier le seuil");
    const modale = screen.getByRole("dialog", { name: "Acquisition des cas" });
    await utilisateur.type(within(modale).getByLabelText("Seuil d'acquisition nosocomiale (heures après l'admission)"), "0");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer le seuil" }));

    // Assert
    expect(await within(modale).findByText("Indiquez un seuil de 1 à 720 heures, ou laissez le champ vide.")).toBeInTheDocument();
  });

  it("signale un échec de lecture du seuil", async () => {
    // Arrange
    const surveillance = memoire();
    surveillance.lireSeuilNosocomial = () => Promise.reject(new Error("panne"));

    // Act
    rendreRoute(CHEMIN, { surveillance });

    // Assert
    const section = (await screen.findByRole("heading", { name: "Acquisition des cas" })).closest("section");
    expect(await within(section ?? document.body).findByRole("alert")).toBeInTheDocument();
  });

  it("présente un seuil déjà fixé à la modification", async () => {
    // Arrange
    const surveillance = memoire();
    surveillance.seuil = 72;

    // Act
    await ouvrir(surveillance, "Modifier le seuil");

    // Assert
    expect(screen.getByLabelText("Seuil d'acquisition nosocomiale (heures après l'admission)")).toHaveValue(72);
    expect(screen.getByText("Un cas débutant au moins 72 h après l'admission est nosocomial.")).toBeInTheDocument();
  });

  it("annonce l'absence de seuil", async () => {
    // Act
    rendreRoute(CHEMIN, { surveillance: memoire() });

    // Assert
    expect(await screen.findByText("Aucun seuil : les nouveaux cas restent d'acquisition indéterminée.")).toBeInTheDocument();
  });
});

describe("PageSurveillance", () => {
  it("présente le catalogue des programmes et l'état des versions de chaque définition", async () => {
    // Act
    const { container } = rendreRoute(CHEMIN, { surveillance: memoire(SARM, ERV) });

    // Assert
    expect(await screen.findByText("programme — Programmes")).toBeInTheDocument();
    expect(await screen.findByRole("cell", { name: "Version 1 en vigueur depuis le 2026-01-01 · brouillon 2" })).toBeInTheDocument();
    expect(screen.getByRole("cell", { name: "Aucune version publiée" })).toBeInTheDocument();
    expect(screen.getByRole("cell", { name: "p-inconnu" })).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Approuver et publier sarm" })).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "Approuver et publier erv" })).not.toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "Simuler erv" })).not.toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("indique l'absence de définition et de désignation", async () => {
    // Act
    rendreRoute(CHEMIN);

    // Assert
    expect(await screen.findByText("Aucun catalogue des programmes n'est désigné.")).toBeInTheDocument();
    expect(await screen.findByText("Aucune définition de surveillance.")).toBeInTheDocument();
  });

  it("crée une définition d'un programme en vigueur", async () => {
    // Arrange
    const surveillance = memoire();
    const { utilisateur, container } = await ouvrir(surveillance, "Nouvelle définition");
    expect(within(modale()).queryByRole("option", { name: "ANCIEN — ANCIEN" })).not.toBeInTheDocument();
    await utilisateur.type(within(modale()).getByLabelText("Code"), "sarm-nosocomial");
    await utilisateur.type(within(modale()).getByLabelText("Libellé (français)"), "SARM nosocomial");
    await utilisateur.selectOptions(within(modale()).getByLabelText("Programme"), "SARM — SARM");
    expect(await violations(container)).toEqual([]);

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Enregistrer la définition" }));

    // Assert
    expect(await screen.findByRole("cell", { name: "sarm-nosocomial — SARM nosocomial" })).toBeInTheDocument();
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("explique un programme manquant", async () => {
    // Arrange
    const { utilisateur } = await ouvrir(memoire(), "Nouvelle définition");

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Enregistrer la définition" }));

    // Assert
    expect(await within(modale()).findByText("Choisissez un programme en vigueur de votre organisation.")).toBeInTheDocument();
  });

  it("rédige un brouillon avec des organismes, un spécimen et un délai", async () => {
    // Arrange
    const surveillance = memoire(ERV, SARM);
    const { utilisateur, container } = await ouvrir(surveillance, "Rédiger une version de erv");
    expect(await violations(container)).toEqual([]);
    await utilisateur.click(within(modale()).getByRole("checkbox", { name: "VRE — VRE" }));
    await utilisateur.click(within(modale()).getByRole("checkbox", { name: "HEMOC — HEMOC" }));
    await utilisateur.type(within(modale()).getByLabelText("Délai minimal depuis l'admission (heures)"), "48");

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Enregistrer le brouillon" }));

    // Assert
    await waitFor(() => { expect(screen.queryByRole("dialog")).not.toBeInTheDocument(); });
    expect(surveillance.definitions[0]?.versions).toEqual([{ numero: 1, auteur: "moi", effetDu: null, approbateur: null, criteres: [
      { type: "ORGANISME", valeurs: ["o-erv"], heures: null }, { type: "SPECIMEN", valeurs: ["s-bc"], heures: null },
      { type: "DELAI_ADMISSION", valeurs: [], heures: 48 }] }]);
  });

  it("rédige un critère d'exposition quand le tenant a désigné ses types (ST-03 bis)", async () => {
    // Arrange
    const surveillance = new SurveillanceMemoire({ ...PARAMETRES, expositions: [valeur("x-vent", "VENTILATEUR")] });
    surveillance.definitions = [ERV];
    const { utilisateur } = await ouvrir(surveillance, "Rédiger une version de erv");
    await utilisateur.click(within(modale()).getByRole("checkbox", { name: "VENTILATEUR — VENTILATEUR" }));
    await utilisateur.type(within(modale()).getByLabelText("Durée minimale d'exposition (heures)"), "48");
    await utilisateur.type(within(modale()).getByLabelText("Délai maximal depuis le retrait (heures)"), "24");

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Enregistrer le brouillon" }));

    // Assert
    await waitFor(() => { expect(screen.queryByRole("dialog")).not.toBeInTheDocument(); });
    expect(surveillance.definitions[0]?.versions.at(-1)?.criteres).toEqual([
      { type: "EXPOSITION", valeurs: ["x-vent"], heures: 48, heuresRetrait: 24 }]);
  });

  it("explique qu'au moins un critère est requis", async () => {
    // Arrange
    const { utilisateur, container } = await ouvrir(memoire(ERV), "Rédiger une version de erv");

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Enregistrer le brouillon" }));

    // Assert
    const message = await within(modale()).findByText("Renseignez au moins un critère (10 au plus).");
    expect(within(modale()).getByRole("group", { name: "Types de spécimen" })).toHaveAccessibleDescription(message.textContent);
    expect(await violations(container)).toEqual([]);
  });

  it("signale l'absence de valeurs du laboratoire", async () => {
    // Arrange
    const surveillance = new SurveillanceMemoire({ ...PARAMETRES, organismes: [], specimens: [] });
    surveillance.definitions = [ERV];

    // Act
    await ouvrir(surveillance, "Rédiger une version de erv");

    // Assert
    expect(within(modale()).getAllByText("Aucune valeur en vigueur : désignez les catalogues du laboratoire.")).toHaveLength(2);
  });

  it("approuve et publie le brouillon à la date d'effet saisie", async () => {
    // Arrange
    const surveillance = memoire(SARM);
    const { utilisateur } = await ouvrir(surveillance, "Approuver et publier sarm");
    await utilisateur.type(within(modale()).getByLabelText("Date d'effet"), "2026-03-01");

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Approuver et publier" }));

    // Assert
    expect(await screen.findByRole("cell", { name: "Version 2 en vigueur depuis le 2026-03-01" })).toBeInTheDocument();
  });

  it("annonce le refus d'une auto-approbation", async () => {
    // Arrange
    const surveillance = memoire(SARM);
    surveillance.publier = () => Promise.reject(new ErreurApi(422, "surveillance.definition.auto-approbation"));
    const { utilisateur } = await ouvrir(surveillance, "Approuver et publier sarm");

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Approuver et publier" }));

    // Assert
    expect(await within(modale()).findByRole("alert")).toHaveTextContent("une autre personne doit l'approuver");
  });

  it.each([[false, "12 résultats évalués, 3 cas candidats."], [true, "Simulation tronquée à 10 000 résultats."]])(
    "simule le brouillon sans créer de cas (tronquée : %s)", async (estTronquee, attendu) => {
      // Arrange
      const surveillance = memoire(SARM);
      surveillance.simulation = { resultatsEvalues: 12, candidats: 3, estTronquee };
      const { utilisateur } = await ouvrir(surveillance, "Simuler sarm");
      await utilisateur.type(within(modale()).getByLabelText("Nombre de jours de résultats"), "30");

      // Act
      await utilisateur.click(within(modale()).getByRole("button", { name: "Lancer la simulation" }));

      // Assert
      expect(await within(modale()).findByRole("status")).toHaveTextContent(attendu);
    });

  it("simule la version publiée quand il n'y a pas de brouillon", async () => {
    // Arrange
    const definition: Definition = { ...SARM, versions: [PUBLIEE] };

    // Act
    await ouvrir(memoire(definition), "Simuler sarm");

    // Assert
    expect(within(modale()).getByRole("heading", { name: "Simuler la version 1 de sarm" })).toBeInTheDocument();
  });

  it("annonce une période de simulation refusée", async () => {
    // Arrange
    const surveillance = memoire(SARM);
    surveillance.simuler = () => Promise.reject(new ErreurApi(400, "commun.validation.invalide",
      [{ champ: "jours", code: "surveillance.simulation.periode-invalide" }]));
    const { utilisateur } = await ouvrir(surveillance, "Simuler sarm");

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Lancer la simulation" }));

    // Assert
    expect(await within(modale()).findByText("Indiquez une période de 1 à 90 jours.")).toBeInTheDocument();
  });

  it("désigne puis retire le catalogue des programmes", async () => {
    // Arrange
    const surveillance = memoire();
    const { utilisateur } = await ouvrir(surveillance, "Désigner le catalogue des programmes");
    expect(within(modale()).getByLabelText("Catalogue des programmes")).toHaveValue("k-prog");
    await utilisateur.selectOptions(within(modale()).getByLabelText("Catalogue des programmes"), "Aucun");

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Enregistrer la désignation" }));

    // Assert
    await waitFor(() => { expect(surveillance.parametres.catalogueProgrammesId).toBeNull(); });
    expect(await screen.findByText("Aucun catalogue des programmes n'est désigné.")).toBeInTheDocument();
  });

  it("annonce un refus de désignation", async () => {
    // Arrange
    const surveillance = memoire();
    surveillance.designer = () => Promise.reject(new ErreurApi(403, "commun.securite.acces-refuse"));
    const { utilisateur } = await ouvrir(surveillance, "Désigner le catalogue des programmes");

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Enregistrer la désignation" }));

    // Assert
    expect(await within(modale()).findByRole("alert")).toBeInTheDocument();
  });

  it("annonce un refus de lecture des paramètres", async () => {
    // Arrange
    const surveillance = memoire();
    surveillance.lireParametres = () => Promise.reject(new ErreurApi(403, "commun.securite.acces-refuse"));

    // Act
    rendreRoute(CHEMIN, { surveillance });

    // Assert
    expect(await screen.findByRole("alert")).toHaveTextContent("Vous n'avez pas la permission pour cette action.");
  });

  it("annonce un refus de lecture des définitions", async () => {
    // Arrange
    const surveillance = memoire();
    surveillance.listerDefinitions = () => Promise.reject(new ErreurApi(403, "commun.securite.acces-refuse"));

    // Act
    rendreRoute(CHEMIN, { surveillance });

    // Assert
    expect(await screen.findByRole("alert")).toHaveTextContent("Vous n'avez pas la permission pour cette action.");
  });

  it("ouvre la désignation sans catalogue préchoisi quand rien n'est désigné", async () => {
    // Arrange
    const surveillance = new SurveillanceMemoire({ ...PARAMETRES, catalogueProgrammesId: null });

    // Act
    await ouvrir(surveillance, "Désigner le catalogue des programmes");

    // Assert
    expect(within(modale()).getByLabelText("Catalogue des programmes")).toHaveValue("");
  });

  it("publie aujourd'hui sans date d'effet saisie", async () => {
    // Arrange
    const { utilisateur } = await ouvrir(memoire(SARM), "Approuver et publier sarm");

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Approuver et publier" }));

    // Assert
    expect(await screen.findByRole("cell", { name: "Version 2 en vigueur depuis le 2026-11-11" })).toBeInTheDocument();
  });

  it("remplace le brouillon d'une définition déjà publiée", async () => {
    // Arrange
    const surveillance = memoire(SARM);
    const { utilisateur } = await ouvrir(surveillance, "Rédiger une version de sarm");
    await utilisateur.click(within(modale()).getByRole("checkbox", { name: "MRSA — MRSA" }));

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Enregistrer le brouillon" }));

    // Assert
    await waitFor(() => { expect(surveillance.definitions[0]?.versions.map((version) => version.numero)).toEqual([1, 2]); });
  });

  it("désigne les catalogues du workflow puis définit l'état initial et les transitions", async () => {
    // Arrange
    const surveillance = memoire();
    surveillance.parametres = { ...PARAMETRES, catalogues: [...PARAMETRES.catalogues,
      { id: "k-e", code: "etat-cas", libelles: { "fr-CA": "États" } }, { id: "k-m", code: "motif", libelles: { "fr-CA": "Motifs" } }],
    etats: [valeur("e-av", "A-VALIDER"), valeur("e-conf", "CONFIRME"), valeur("e-vieux", "VIEUX", false)] };
    const { utilisateur, container } = await ouvrir(surveillance, "Configurer le workflow des cas");
    expect(await violations(container)).toEqual([]);
    await utilisateur.selectOptions(within(modale()).getByLabelText("Catalogue des états"), "k-e");
    await utilisateur.selectOptions(within(modale()).getByLabelText("Catalogue des motifs de décision"), "k-m");
    await utilisateur.click(within(modale()).getByRole("button", { name: "Enregistrer les catalogues" }));
    await waitFor(() => expect(surveillance.parametres.workflow.catalogueEtatsId).toBe("k-e"));
    await utilisateur.selectOptions(within(modale()).getByLabelText("État initial d'un cas sans décision"), "e-av");
    await utilisateur.click(within(modale()).getByRole("checkbox", { name: "A-VALIDER — A-VALIDER → CONFIRME — CONFIRME" }));

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Enregistrer les règles" }));

    // Assert
    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(surveillance.parametres.workflow).toEqual({ catalogueEtatsId: "k-e", catalogueMotifsId: "k-m", etatInitialId: "e-av",
      transitions: [{ departId: "e-av", arriveeId: "e-conf" }] });
    expect(await screen.findByText("État initial : A-VALIDER — A-VALIDER ; 1 transitions.")).toBeInTheDocument();
  });

  it("coche les transitions déjà permises et refuse des règles sans état initial", async () => {
    // Arrange
    const surveillance = memoire();
    surveillance.parametres = { ...PARAMETRES, etats: [valeur("e-av", "A-VALIDER"), valeur("e-conf", "CONFIRME")],
      workflow: { catalogueEtatsId: "k-e", catalogueMotifsId: null, etatInitialId: null,
        transitions: [{ departId: "e-conf", arriveeId: "e-av" }] } };
    const { utilisateur } = await ouvrir(surveillance, "Configurer le workflow des cas");
    expect(within(modale()).getByRole("checkbox", { name: "CONFIRME — CONFIRME → A-VALIDER — A-VALIDER" })).toBeChecked();

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Enregistrer les règles" }));

    // Assert
    expect(await within(modale()).findByText("Choisissez l'état initial.")).toBeInTheDocument();
  });

  it("invite à désigner le catalogue des états et signale un refus de désignation", async () => {
    // Arrange
    const surveillance = memoire();
    surveillance.designerCataloguesWorkflow = () => Promise.reject(new ErreurApi(400, "commun.validation.invalide",
      [{ champ: "catalogueEtatsId", code: "surveillance.parametres.catalogue-inconnu" }]));
    const { utilisateur } = await ouvrir(surveillance, "Configurer le workflow des cas");
    expect(within(modale()).getByText("Aucun état en vigueur : désignez puis enregistrez le catalogue des états.")).toBeInTheDocument();

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Enregistrer les catalogues" }));

    // Assert
    expect(await within(modale()).findByText("Choisissez un catalogue de votre organisation.")).toBeInTheDocument();
    expect(screen.getByText("Le workflow des cas n'est pas configuré.")).toBeInTheDocument();
  });
});

