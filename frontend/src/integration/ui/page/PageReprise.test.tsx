import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { IntegrationMemoire } from "../../../test/IntegrationMemoire";
import { rendreRoute } from "../../../test/rendu";

const CHEMIN = "/administration/reprise";
const FICHIER = "identifiant,agent,debut,fin,motif_fin\nFICTIF-0001,SARM,2025-03-14,,\nINCONNU-1,SARM,2025-03-14,,\n"
  + "INCONNU-2,ERV,2025-01-06,,\nINCONNU-3,ERV,2025-01-06,,\n";

const FICHIER_PRECAUTIONS = "identifiant,installation,type,motif,debut,fin,motif_levee\n"
  + "FICTIF-0001,HULL,CONTACT,SARM,2025-03-14 08:30,,\n";

const FICHIER_CAS = "identifiant,installation,programme,etat,debut\nFICTIF-0001,HULL,BSARM,CONF,2025-03-14\n";

const FICHIER_ECLOSIONS = "numero,installations,categorie,agent,mesures,debut,cloture\nFICTIF-ECL-01,HULL|GAT,COURTE,NORO,ISOL,2025-03-14,\n";

function integration() {
  return new IntegrationMemoire([], [], [], ["DOSSIER", "NAM"]);
}

describe("PageReprise", () => {
  it("reprend des portages au gabarit et affiche le rapport, ses lignes rejetées et l'historique (ST-47, CA-2, CA-5)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const doublure = integration();
    const { container } = rendreRoute(CHEMIN, { integration: doublure });
    expect(await screen.findByText("Aucune reprise effectuée.", {}, { timeout: 5000 })).toBeInTheDocument();
    await utilisateur.click(screen.getByRole("button", { name: "Reprendre des portages" }));
    const modale = screen.getByRole("dialog");
    await within(modale).findByRole("option", { name: "DOSSIER" });
    await utilisateur.selectOptions(within(modale).getByLabelText("Type d'identifiant du patient"), "DOSSIER");
    await utilisateur.type(within(modale).getByLabelText(/Système source des codes/), " SPI ");
    await utilisateur.upload(within(modale).getByLabelText("Fichier des portages"), new File([FICHIER], "portages.csv", { type: "text/csv" }));
    expect(await violations(container)).toEqual([]);

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Lancer la reprise" }));

    // Assert
    expect(await screen.findByRole("heading", { name: /Rapport de la reprise du/ })).toBeInTheDocument();
    expect(await screen.findByRole("table", { name: "Lignes rejetées" })).toHaveTextContent("Aucun patient ne porte cet identifiant.");
    expect(screen.getByRole("table", { name: "Lignes rejetées" })).not.toHaveTextContent("INCONNU");
    expect(await screen.findByRole("table", { name: "Reprises effectuées" })).toBeInTheDocument();
    expect(doublure.derniereReprise).toMatchObject({ typeIdentifiant: "DOSSIER", description: null });
    expect(await violations(container)).toEqual([]);
  });

  it("parcourt les lignes rejetées page par page (ST-47, CA-5)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const doublure = integration();
    await doublure.reprendre("PORTAGE", { contenu: FICHIER, typeIdentifiant: "DOSSIER", systemeSource: "SPI", description: null, depuis: null, agents: [] });
    rendreRoute(CHEMIN, { integration: doublure });
    await utilisateur.click(await screen.findByRole("button", { name: /Voir le rapport de la reprise du/ }, { timeout: 5000 }));
    await screen.findByRole("table", { name: "Lignes rejetées" });

    // Act
    await utilisateur.click(within(screen.getByRole("region", { name: /Rapport de la reprise du/ })).getByRole("button", { name: "Page suivante" }));

    // Assert
    expect(await screen.findByRole("cell", { name: "5" })).toBeInTheDocument();
  });

  it("transmet la description d'un fichier hors gabarit (ST-47, CA-3)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const doublure = integration();
    const { container } = rendreRoute(CHEMIN, { integration: doublure });
    await utilisateur.click(await screen.findByRole("button", { name: "Reprendre des portages" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog");
    await within(modale).findByRole("option", { name: "DOSSIER" });
    await utilisateur.selectOptions(within(modale).getByLabelText("Type d'identifiant du patient"), "DOSSIER");
    await utilisateur.click(within(modale).getByLabelText("Décrit ci-dessous"));
    await utilisateur.selectOptions(within(modale).getByLabelText("Séparateur de colonnes"), "Point-virgule (;)");
    await utilisateur.clear(within(modale).getByLabelText("Colonne : identifiant du patient (obligatoire)"));
    await utilisateur.type(within(modale).getByLabelText("Colonne : identifiant du patient (obligatoire)"), "dossier");
    await utilisateur.clear(within(modale).getByLabelText("Format des dates"));
    await utilisateur.type(within(modale).getByLabelText("Format des dates"), "dd/MM/yyyy");
    await utilisateur.upload(within(modale).getByLabelText("Fichier des portages"), new File(["dossier;agent;debut\nD-1;SARM;14/03/2025"],
      "portages.csv", { type: "text/csv" }));
    expect(await violations(container)).toEqual([]);

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Lancer la reprise" }));

    // Assert
    expect(await screen.findByRole("heading", { name: /Rapport de la reprise du/ })).toBeInTheDocument();
    expect(doublure.derniereReprise?.description).toMatchObject({ separateur: ";", formatDate: "dd/MM/yyyy",
      colonnes: { IDENTIFIANT: "dossier", AGENT: "agent", DEBUT: "debut" } });
  });

  it("annonce sous la légende la colonne obligatoire non désignée (ST-47, CA-3)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute(CHEMIN, { integration: integration() });
    await utilisateur.click(await screen.findByRole("button", { name: "Reprendre des portages" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog");
    await within(modale).findByRole("option", { name: "DOSSIER" });
    await utilisateur.selectOptions(within(modale).getByLabelText("Type d'identifiant du patient"), "DOSSIER");
    await utilisateur.click(within(modale).getByLabelText("Décrit ci-dessous"));
    await utilisateur.clear(within(modale).getByLabelText("Colonne : identifiant du patient (obligatoire)"));
    await utilisateur.upload(within(modale).getByLabelText("Fichier des portages"), new File([FICHIER], "portages.csv", { type: "text/csv" }));

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Lancer la reprise" }));

    // Assert
    expect(await within(modale).findByRole("group", { name: "Colonnes du fichier" })).toHaveAccessibleDescription(
      /Désignez la colonne de chaque donnée obligatoire/);
    expect(await violations(container)).toEqual([]);
  });

  it("refuse une reprise sans fichier ni type d'identifiant et dit quoi corriger", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute(CHEMIN, { integration: integration() });
    await utilisateur.click(await screen.findByRole("button", { name: "Reprendre des portages" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Lancer la reprise" }));

    // Assert
    expect(await within(modale).findByText(/Le fichier est vide/)).toBeInTheDocument();
    expect(within(modale).getAllByText("Choisissez un type d'identifiant actif.")).not.toHaveLength(0);
    expect(await violations(container)).toEqual([]);
  });

  it("télécharge le gabarit publié de chaque nature (ST-47, ST-48, CA-1)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const doublure = integration();
    rendreRoute(CHEMIN, { integration: doublure });
    const bouton = await screen.findByRole("button", { name: "Télécharger le gabarit des précautions" }, { timeout: 5000 });

    // Act
    await utilisateur.click(bouton);

    // Assert
    expect(await screen.findByRole("button", { name: "Télécharger le gabarit des précautions" })).toBeEnabled();
    expect(screen.getByRole("button", { name: "Télécharger le gabarit des portages" })).toBeEnabled();
    expect(doublure.gabaritsDemandes).toEqual(["PRECAUTION"]);
  });

  it("annonce un refus de lecture de l'historique et du gabarit", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const doublure = integration();
    doublure.estRepriseRefusee = true;
    rendreRoute(CHEMIN, { integration: doublure });
    const bouton = await screen.findByRole("button", { name: "Télécharger le gabarit des portages" }, { timeout: 5000 });

    // Act
    await utilisateur.click(bouton);

    // Assert
    expect(await screen.findAllByRole("alert")).toHaveLength(2);
  });

  it("écrit le taux de rejet de l'historique selon la langue, dans une région défilable", async () => {
    // Arrange
    const doublure = integration();
    doublure.reprises = [{ id: "r-taux", nature: "PORTAGE", chargeLe: "2026-12-05T14:00:00Z", depuis: null, agents: [], lues: 8, reprises: 7, horsProfondeur: 0,
      doublons: 0, rejetees: 1, tauxRejet: 12.5 }];

    // Act
    rendreRoute(CHEMIN, { integration: doublure });

    // Assert
    const region = await screen.findByRole("region", { name: "Tableau des reprises (défilable)" }, { timeout: 5000 });
    expect(within(region).getByText(/^12,5\s%$/)).toBeInTheDocument();
  });

  it("annonce un refus de lecture des lignes rejetées d'un rapport", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const doublure = integration();
    doublure.reprises = [{ id: "r-inconnue", nature: "PORTAGE", chargeLe: "2026-12-05T14:00:00Z", depuis: null, agents: [], lues: 2, reprises: 1, horsProfondeur: 0,
      doublons: 0, rejetees: 1, tauxRejet: 50 }];
    rendreRoute(CHEMIN, { integration: doublure });
    const bouton = await screen.findByRole("button", { name: /Voir le rapport de la reprise du/ }, { timeout: 5000 });

    // Act
    await utilisateur.click(bouton);

    // Assert
    expect(await within(screen.getByRole("region", { name: /Rapport de la reprise du/ })).findByRole("alert")).toBeInTheDocument();
  });

  it("revient au gabarit publié et retire la description des colonnes", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute(CHEMIN, { integration: integration() });
    await utilisateur.click(await screen.findByRole("button", { name: "Reprendre des portages" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog");
    await utilisateur.click(within(modale).getByLabelText("Décrit ci-dessous"));

    // Act
    await utilisateur.click(within(modale).getByLabelText("Au gabarit publié"));

    // Assert
    expect(within(modale).queryByRole("group", { name: "Colonnes du fichier" })).not.toBeInTheDocument();
  });

  it("ferme la modale sans reprendre", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute(CHEMIN, { integration: integration() });
    await utilisateur.click(await screen.findByRole("button", { name: "Reprendre des portages" }, { timeout: 5000 }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Fermer" }));

    // Assert
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("transmet l'identité de l'usager désignée pour créer un dossier absent (ST-53, CA-8)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const doublure = integration();
    const { container } = rendreRoute(CHEMIN, { integration: doublure });
    await utilisateur.click(await screen.findByRole("button", { name: "Reprendre des portages" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog");
    await within(modale).findByRole("option", { name: "NAM" });
    await utilisateur.selectOptions(within(modale).getByLabelText("Type d'identifiant du patient"), "NAM");
    await utilisateur.click(within(modale).getByLabelText("Décrit ci-dessous"));
    await utilisateur.type(within(modale).getByLabelText("Colonne : nom de l'usager (crée le dossier absent)"), "nom");
    await utilisateur.type(within(modale).getByLabelText("Colonne : prénom de l'usager"), "prenom");
    await utilisateur.type(within(modale).getByLabelText("Colonne : date de naissance de l'usager"), "naissance");
    await utilisateur.upload(within(modale).getByLabelText("Fichier des portages"), new File(
      ["identifiant,agent,debut,nom,prenom,naissance\nFICTIF-9,SARM,2025-03-14,Fictif,Lise,1950-05-02"], "portages.csv", { type: "text/csv" }));
    expect(await violations(container)).toEqual([]);

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Lancer la reprise" }));

    // Assert
    expect(await screen.findByRole("heading", { name: /Rapport de la reprise du/ })).toBeInTheDocument();
    expect(doublure.derniereReprise?.description?.colonnes).toMatchObject({ NOM: "nom", PRENOM: "prenom", NAISSANCE: "naissance" });
  });

  it("rend conforme la modale des précautions remplie (ST-48, CA-9)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute(CHEMIN, { integration: integration() });
    await utilisateur.click(await screen.findByRole("button", { name: "Reprendre des précautions" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog", { name: "Reprendre des précautions" });
    await within(modale).findByRole("option", { name: "DOSSIER" });
    await utilisateur.selectOptions(within(modale).getByLabelText("Type d'identifiant du patient"), "DOSSIER");
    await utilisateur.click(within(modale).getByLabelText("Décrit ci-dessous"));

    // Act
    await utilisateur.upload(within(modale).getByLabelText("Fichier des précautions"), new File([FICHIER_PRECAUTIONS], "precautions.csv",
      { type: "text/csv" }));

    // Assert
    expect(await violations(container)).toEqual([]);
  });

  it("reprend des précautions au gabarit des précautions (ST-48, CA-2, CA-9)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const doublure = integration();
    const { container } = rendreRoute(CHEMIN, { integration: doublure });
    await utilisateur.click(await screen.findByRole("button", { name: "Reprendre des précautions" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog", { name: "Reprendre des précautions" });
    await within(modale).findByRole("option", { name: "DOSSIER" });
    await utilisateur.selectOptions(within(modale).getByLabelText("Type d'identifiant du patient"), "DOSSIER");
    await utilisateur.type(within(modale).getByLabelText(/Système source des codes/), "SPI");
    await utilisateur.upload(within(modale).getByLabelText("Fichier des précautions"), new File([FICHIER_PRECAUTIONS], "precautions.csv",
      { type: "text/csv" }));

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Lancer la reprise" }));

    // Assert
    expect(await screen.findByRole("heading", { name: /Rapport de la reprise du/ })).toBeInTheDocument();
    expect(doublure.derniereNature).toBe("PRECAUTION");
    expect(within(await screen.findByRole("table", { name: "Reprises effectuées" })).getByText("Précautions")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("reprend des cas au gabarit des cas et les inscrit à l'historique (ST-49, CA-2, CA-10)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const doublure = integration();
    const { container } = rendreRoute(CHEMIN, { integration: doublure });
    await utilisateur.click(await screen.findByRole("button", { name: "Reprendre des cas" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog", { name: "Reprendre des cas" });
    await within(modale).findByRole("option", { name: "DOSSIER" });
    await utilisateur.selectOptions(within(modale).getByLabelText("Type d'identifiant du patient"), "DOSSIER");
    await utilisateur.type(within(modale).getByLabelText(/Système source des codes/), "SPI");
    await utilisateur.upload(within(modale).getByLabelText("Fichier des cas"), new File([FICHIER_CAS], "cas.csv", { type: "text/csv" }));

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Lancer la reprise" }));

    // Assert
    expect(await screen.findByRole("heading", { name: /Rapport de la reprise du/ })).toBeInTheDocument();
    expect(doublure.derniereNature).toBe("CAS");
    expect(within(await screen.findByRole("table", { name: "Reprises effectuées" })).getByText("Cas")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("rend conforme la modale des cas décrite, chaque donnée signalée obligatoire (ST-49, CA-3, CA-10)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute(CHEMIN, { integration: integration() });
    await utilisateur.click(await screen.findByRole("button", { name: "Reprendre des cas" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog", { name: "Reprendre des cas" });

    // Act
    await utilisateur.click(within(modale).getByLabelText("Décrit ci-dessous"));

    // Assert
    expect(within(modale).getByLabelText("Colonne : code du programme (obligatoire)")).toHaveValue("programme");
    expect(within(modale).getByLabelText("Colonne : code de l'état du cas (obligatoire)")).toHaveValue("etat");
    expect(await violations(container)).toEqual([]);
  });

  it("reprend des éclosions sans type d'identifiant et les inscrit à l'historique (ST-50, CA-2, CA-10)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const doublure = integration();
    const { container } = rendreRoute(CHEMIN, { integration: doublure });
    await utilisateur.click(await screen.findByRole("button", { name: "Reprendre des éclosions" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog", { name: "Reprendre des éclosions" });
    await utilisateur.type(within(modale).getByLabelText(/Système source des codes/), "SPI");
    await utilisateur.upload(within(modale).getByLabelText("Fichier des éclosions"), new File([FICHIER_ECLOSIONS], "eclosions.csv",
      { type: "text/csv" }));

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Lancer la reprise" }));

    // Assert
    expect(await screen.findByRole("heading", { name: /Rapport de la reprise du/ })).toBeInTheDocument();
    expect(doublure.derniereNature).toBe("ECLOSION");
    expect(doublure.derniereReprise?.typeIdentifiant).toBe("");
    expect(within(await screen.findByRole("table", { name: "Reprises effectuées" })).getByText("Éclosions")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("rend conforme la modale des éclosions décrite, sans type d'identifiant (ST-50, CA-3, CA-10)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute(CHEMIN, { integration: integration() });
    await utilisateur.click(await screen.findByRole("button", { name: "Reprendre des éclosions" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog", { name: "Reprendre des éclosions" });

    // Act
    await utilisateur.click(within(modale).getByLabelText("Décrit ci-dessous"));

    // Assert
    expect(within(modale).queryByLabelText("Type d'identifiant du patient")).not.toBeInTheDocument();
    expect(within(modale).getByLabelText("Colonne : codes des installations, séparés par | (obligatoire)")).toHaveValue("installations");
    expect(within(modale).getByLabelText("Colonne : date de clôture")).toHaveValue("cloture");
    expect(await violations(container)).toEqual([]);
  });

  it("télécharge le gabarit des éclosions (ST-50, CA-1)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const doublure = integration();
    rendreRoute(CHEMIN, { integration: doublure });
    const bouton = await screen.findByRole("button", { name: "Télécharger le gabarit des éclosions" }, { timeout: 5000 });

    // Act
    await utilisateur.click(bouton);

    // Assert
    expect(await screen.findByRole("button", { name: "Télécharger le gabarit des éclosions" })).toBeEnabled();
    expect(doublure.gabaritsDemandes).toEqual(["ECLOSION"]);
  });

  it("télécharge le gabarit des cas (ST-49, CA-1)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const doublure = integration();
    rendreRoute(CHEMIN, { integration: doublure });
    const bouton = await screen.findByRole("button", { name: "Télécharger le gabarit des cas" }, { timeout: 5000 });

    // Act
    await utilisateur.click(bouton);

    // Assert
    expect(await screen.findByRole("button", { name: "Télécharger le gabarit des cas" })).toBeEnabled();
    expect(doublure.gabaritsDemandes).toEqual(["CAS"]);
  });

  it("propose les colonnes et le format du gabarit des précautions pour un fichier décrit (ST-48, CA-3)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const doublure = integration();
    rendreRoute(CHEMIN, { integration: doublure });
    await utilisateur.click(await screen.findByRole("button", { name: "Reprendre des précautions" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog");
    await within(modale).findByRole("option", { name: "DOSSIER" });
    await utilisateur.selectOptions(within(modale).getByLabelText("Type d'identifiant du patient"), "DOSSIER");
    await utilisateur.click(within(modale).getByLabelText("Décrit ci-dessous"));
    await utilisateur.clear(within(modale).getByLabelText("Colonne : code de l'installation (obligatoire)"));
    await utilisateur.type(within(modale).getByLabelText("Colonne : code de l'installation (obligatoire)"), "site");
    await utilisateur.upload(within(modale).getByLabelText("Fichier des précautions"), new File([FICHIER_PRECAUTIONS], "precautions.csv",
      { type: "text/csv" }));

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Lancer la reprise" }));

    // Assert
    expect(await screen.findByRole("heading", { name: /Rapport de la reprise du/ })).toBeInTheDocument();
    expect(doublure.derniereReprise?.description).toEqual({ separateur: ",", formatDate: "yyyy-MM-dd HH:mm",
      colonnes: { IDENTIFIANT: "identifiant", INSTALLATION: "site", TYPE: "type", MOTIF: "motif", DEBUT: "debut", FIN: "fin",
        MOTIF_LEVEE: "motif_levee" } });
  });
  it("transmet la date « Reprendre depuis » et les agents retenus, puis les rend au rapport (ST-52, CA-2, CA-4, CA-7)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const doublure = integration();
    const { container } = rendreRoute(CHEMIN, { integration: doublure });
    await utilisateur.click(await screen.findByRole("button", { name: "Reprendre des portages" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog");
    await within(modale).findByRole("option", { name: "DOSSIER" });
    await utilisateur.selectOptions(within(modale).getByLabelText("Type d'identifiant du patient"), "DOSSIER");
    await utilisateur.type(within(modale).getByLabelText(/Système source des codes/), "SPI");
    const depuis = within(modale).getByLabelText("Reprendre depuis");
    expect(depuis).toHaveValue(new Date(Date.UTC(new Date().getFullYear() - 2, new Date().getMonth(), new Date().getDate()))
      .toISOString().slice(0, 10));
    await utilisateur.clear(depuis);
    await utilisateur.type(depuis, "2011-01-01");
    await utilisateur.type(within(modale).getByLabelText("Agents à reprendre (facultatif)"), "sarm, ERV");
    await utilisateur.upload(within(modale).getByLabelText("Fichier des portages"), new File([FICHIER], "portages.csv", { type: "text/csv" }));
    expect(await violations(container)).toEqual([]);

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Lancer la reprise" }));

    // Assert
    const rapport = await screen.findByRole("region", { name: /Rapport de la reprise du/ });
    expect(doublure.derniereReprise).toMatchObject({ depuis: "2011-01-01", agents: ["sarm", "ERV"] });
    expect(within(rapport).getByText("ERV, SARM")).toBeInTheDocument();
    expect(within(rapport).getByText(/2011/)).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("annonce sous son champ une date « Reprendre depuis » future (ST-52, CA-3)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute(CHEMIN, { integration: integration() });
    await utilisateur.click(await screen.findByRole("button", { name: "Reprendre des portages" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog");
    await within(modale).findByRole("option", { name: "DOSSIER" });
    await utilisateur.selectOptions(within(modale).getByLabelText("Type d'identifiant du patient"), "DOSSIER");
    await utilisateur.type(within(modale).getByLabelText(/Système source des codes/), "SPI");
    await utilisateur.clear(within(modale).getByLabelText("Reprendre depuis"));
    await utilisateur.type(within(modale).getByLabelText("Reprendre depuis"), "2099-01-01");
    await utilisateur.upload(within(modale).getByLabelText("Fichier des portages"), new File([FICHIER], "portages.csv", { type: "text/csv" }));

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Lancer la reprise" }));

    // Assert
    expect(await within(modale).findByText("La date « Reprendre depuis » ne peut pas être postérieure à aujourd'hui.",
      { selector: ".erreur-champ" })).toBeInTheDocument();
    expect(within(modale).getByLabelText("Reprendre depuis")).toHaveAttribute("aria-invalid", "true");
    expect(await violations(container)).toEqual([]);
  });

  it("ne propose pas de filtre d'agents hors des portages et rend une portée non consignée (ST-52, CA-7)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const doublure = integration();
    doublure.reprises = [{ id: "r-ancienne", nature: "PRECAUTION", chargeLe: "2026-12-05T14:00:00Z", depuis: null, agents: [], lues: 1,
      reprises: 1, horsProfondeur: 0, doublons: 0, rejetees: 0, tauxRejet: 0 }];
    rendreRoute(CHEMIN, { integration: doublure });
    await utilisateur.click(await screen.findByRole("button", { name: "Reprendre des précautions" }, { timeout: 5000 }));
    expect(within(screen.getByRole("dialog")).queryByLabelText("Agents à reprendre (facultatif)")).not.toBeInTheDocument();
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: /Fermer/ }));

    // Act
    await utilisateur.click(screen.getByRole("button", { name: /Voir le rapport de la reprise du/ }));

    // Assert
    const rapport = await screen.findByRole("region", { name: /Rapport de la reprise du/ });
    expect(within(rapport).getByText("Non consignée (deux ans)")).toBeInTheDocument();
    expect(within(rapport).getByText("Tous")).toBeInTheDocument();
  });
});
