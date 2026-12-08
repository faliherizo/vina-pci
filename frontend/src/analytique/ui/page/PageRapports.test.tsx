import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { violations } from "../../../test/accessibilite";
import { memoire } from "../../../test/AnalytiqueDonnees";
import { rendreRoute } from "../../../test/rendu";

async function saisirPeriode(utilisateur: ReturnType<typeof userEvent.setup>, zone: HTMLElement): Promise<void> {
  await utilisateur.type(within(zone).getByLabelText("Premier jour"), "2026-03-01");
  await utilisateur.type(within(zone).getByLabelText("Dernier jour"), "2026-03-31");
}

describe("PageRapports", () => {
  it("calcule le taux d'un indicateur avec sa définition, sa version, son périmètre et sa période", async () => {
    // Arrange
    const analytique = memoire();
    analytique.resultat = { numerateur: 2, denominateur: 22, valeur: 90.91 };
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await screen.findByRole("form", { name: "Taux d'un indicateur" }, { timeout: 5000 });
    await within(formulaire).findByRole("option", { name: "sarm-1000 — SARM nosocomial" });
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Indicateur"), "ind-sarm");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Installation"), "i-hull");
    await saisirPeriode(utilisateur, formulaire);

    // Act
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Calculer" }));

    // Assert
    const resultat = await screen.findByRole("region", { name: "sarm-1000 — SARM nosocomial" });
    expect(resultat).toHaveTextContent("90.91 pour 1000");
    expect(resultat).toHaveTextContent("HULL — Hôpital de Hull");
    expect(resultat).toHaveTextContent("Du 2026-03-01 au 2026-03-31");
    expect(await violations(container)).toEqual([]);
  });

  it("annonce un taux non calculable et exporte le résultat dans le format choisi", async () => {
    // Arrange
    const analytique = memoire();
    const clic = vi.spyOn(HTMLAnchorElement.prototype, "click").mockImplementation(() => undefined);
    const utilisateur = userEvent.setup();
    rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await screen.findByRole("form", { name: "Taux d'un indicateur" }, { timeout: 5000 });
    await within(formulaire).findByRole("option", { name: "sarm-1000 — SARM nosocomial" });
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Indicateur"), "ind-sarm");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Installation"), "i-hull");
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Calculer" }));

    // Act
    await utilisateur.click(await screen.findByRole("button", { name: "Exporter en PPTX" }));

    // Assert
    expect(screen.getByText("Non calculable : le dénominateur est nul.")).toBeInTheDocument();
    await vi.waitFor(() => { expect(clic).toHaveBeenCalledOnce(); });
    expect(analytique.exports).toEqual([{ demande: { indicateurId: "ind-sarm", installationId: "i-hull", debut: "", fin: "" }, format: "PPTX" }]);
    clic.mockRestore();
  });

  it("signale l'échec d'un export de résultat", async () => {
    // Arrange
    const analytique = memoire();
    analytique.exporterResultat = () => Promise.reject(new Error("panne"));
    const utilisateur = userEvent.setup();
    rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await screen.findByRole("form", { name: "Taux d'un indicateur" }, { timeout: 5000 });
    await within(formulaire).findByRole("option", { name: "sarm-1000 — SARM nosocomial" });
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Indicateur"), "ind-sarm");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Installation"), "i-hull");
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Calculer" }));

    // Act
    await utilisateur.click(await screen.findByRole("button", { name: "Exporter en CSV" }));

    // Assert
    expect(await within(screen.getByRole("region", { name: "sarm-1000 — SARM nosocomial" })).findByRole("alert")).toBeInTheDocument();
  });

  it("signale l'installation manquante sur son champ", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/analytique/rapports", { analytique: memoire() });
    const formulaire = await screen.findByRole("form", { name: "Taux d'un indicateur" }, { timeout: 5000 });

    // Act
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Calculer" }));

    // Assert
    expect(await within(formulaire).findByText("Choisissez l'installation.")).toBeInTheDocument();
  });

  it("trace la courbe hebdomadaire et la ventilation par installation", async () => {
    // Arrange
    const analytique = memoire();
    analytique.courbe = { programmeId: "p-sarm", granularite: "SEMAINE", points: [{ debut: "2026-03-01", cas: 1 },
      { debut: "2026-03-08", cas: 0 }], ventilation: [{ installationId: "i-hull", cas: 1 }, { installationId: "i-inconnue", cas: 1 }] };
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await screen.findByRole("form", { name: "Courbe épidémique" }, { timeout: 5000 });
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Programme de surveillance"), "p-sarm");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Pas"), "SEMAINE");
    await saisirPeriode(utilisateur, formulaire);

    // Act
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Tracer la courbe" }));

    // Assert
    const points = await screen.findByRole("table", { name: "Cas par pas de la période" });
    expect(within(points).getByRole("row", { name: "2026-03-08 0" })).toBeInTheDocument();
    const ventilation = screen.getByRole("table", { name: "Cas par installation" });
    expect(within(ventilation).getByRole("row", { name: "HULL — Hôpital de Hull 1" })).toBeInTheDocument();
    expect(within(ventilation).getByRole("row", { name: "i-inconnue 1" })).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("compare la courbe d'un programme à celle d'un second programme, semaine par semaine (A.7.4)", async () => {
    // Arrange
    const analytique = memoire();
    analytique.courbesParProgramme = {
      "p-sarm": { programmeId: "p-sarm", granularite: "SEMAINE", points: [{ debut: "2026-03-01", cas: 2 }], ventilation: [] },
      "p-ancien": { programmeId: "p-ancien", granularite: "SEMAINE", points: [{ debut: "2026-03-01", cas: 1 }, { debut: "2026-03-08", cas: 3 }],
        ventilation: [] },
    };
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await screen.findByRole("form", { name: "Courbe épidémique" }, { timeout: 5000 });
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Programme de surveillance"), "p-sarm");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Comparer avec"), "PROGRAMME");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Programme comparé"), "p-ancien");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Pas"), "SEMAINE");
    await saisirPeriode(utilisateur, formulaire);

    // Act
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Tracer la courbe" }));

    // Assert
    const comparaison = await screen.findByRole("table", { name: "Comparaison des courbes" });
    expect(within(comparaison).getByRole("row", { name: "2026-03-01 2 1" })).toBeInTheDocument();
    expect(within(comparaison).getByRole("row", { name: "2026-03-08 0 3" })).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("annonce une courbe sans cas et l'erreur de programme", async () => {
    // Arrange
    const analytique = memoire();
    analytique.courbe = { programmeId: "p-sarm", granularite: "JOUR", points: [{ debut: "2026-03-01", cas: 0 }], ventilation: [] };
    const utilisateur = userEvent.setup();
    rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await screen.findByRole("form", { name: "Courbe épidémique" }, { timeout: 5000 });
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Tracer la courbe" }));
    await within(formulaire).findByText("Choisissez le programme de surveillance.");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Programme de surveillance"), "p-sarm");

    // Act
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Tracer la courbe" }));

    // Assert
    expect(await screen.findByText("Aucun cas sur la période.")).toBeInTheDocument();
  });

  it("signale l'échec de lecture des paramètres et des indicateurs", async () => {
    // Arrange
    const analytique = memoire();
    analytique.lireParametres = () => Promise.reject(new Error("panne"));
    analytique.listerIndicateurs = () => Promise.reject(new Error("panne"));

    // Act
    rendreRoute("/analytique/rapports", { analytique });

    // Assert
    expect(await screen.findAllByRole("alert", {}, { timeout: 5000 })).toHaveLength(2);
  });
});

describe("PageRapports — export PDF (ST-08 bis)", () => {
  it("exporte le résultat en PDF accessible", async () => {
    // Arrange
    const analytique = memoire();
    const clic = vi.spyOn(HTMLAnchorElement.prototype, "click").mockImplementation(() => undefined);
    const utilisateur = userEvent.setup();
    rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await screen.findByRole("form", { name: "Taux d'un indicateur" }, { timeout: 5000 });
    await within(formulaire).findByRole("option", { name: "sarm-1000 — SARM nosocomial" });
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Indicateur"), "ind-sarm");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Installation"), "i-hull");
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Calculer" }));

    // Act
    await utilisateur.click(await screen.findByRole("button", { name: "Exporter en PDF" }));

    // Assert
    await vi.waitFor(() => { expect(clic).toHaveBeenCalledOnce(); });
    expect(analytique.exports.at(-1)).toMatchObject({ format: "PDF" });
    clic.mockRestore();
  });
});

describe("PageRapports — taux ventilés (ST-16 b)", () => {
  async function calculerVentile(axe: string, exercice?: string): Promise<void> {
    const utilisateur = userEvent.setup();
    const formulaire = await screen.findByRole("form", { name: "Taux d'un indicateur" }, { timeout: 5000 });
    await within(formulaire).findByRole("option", { name: "sarm-1000 — SARM nosocomial" });
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Indicateur"), "ind-sarm");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Installation"), "i-hull");
    await saisirPeriode(utilisateur, formulaire);
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Ventiler par"), axe);
    if (exercice !== undefined) {
      await within(formulaire).findByRole("option", { name: exercice });
      await utilisateur.selectOptions(within(formulaire).getByLabelText("Exercice financier (ventilation par période)"), exercice);
    }
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Calculer" }));
  }

  it("ventile par spécialité, traduit les codes connus et compte à part les cas non attribués", async () => {
    // Arrange
    const analytique = memoire();
    analytique.lignes = [
      { cle: "C|MED", code: "MED", nom: null, libelles: { "fr-CA": "Médecine interne" }, periode: null, numerateur: 2, denominateur: 400,
        valeur: 5 },
      { cle: "C|ORL", code: "ORL", nom: null, libelles: {}, periode: null, numerateur: 0, denominateur: 0, valeur: null }];
    analytique.nonAttribues = 3;
    const { container } = rendreRoute("/analytique/rapports", { analytique });

    // Act
    await calculerVentile("SPECIALITE");

    // Assert
    const tableau = await screen.findByRole("table", { name: "Taux par Spécialité" });
    expect(within(tableau).getByRole("rowheader", { name: "Médecine interne" })).toBeInTheDocument();
    expect(within(tableau).getByRole("rowheader", { name: "Non traduit (ORL)" })).toBeInTheDocument();
    expect(within(tableau).getByRole("rowheader", { name: "Non attribué (cas sans séjour ou sans valeur)" })).toBeInTheDocument();
    expect(tableau).toHaveTextContent("5 pour 1000");
    expect(await violations(container)).toEqual([]);
  });

  it("ventile par type de chirurgie en affichant le code du tenant (ST-21)", async () => {
    // Arrange
    const analytique = memoire();
    analytique.lignes = [{ cle: "HANCHE", code: "HANCHE", nom: null, libelles: {}, periode: null, numerateur: 1, denominateur: 2, valeur: 50 }];
    rendreRoute("/analytique/rapports", { analytique });

    // Act
    await calculerVentile("TYPE_CHIRURGIE");

    // Assert
    const tableau = await screen.findByRole("table", { name: "Taux par Type de chirurgie" });
    expect(within(tableau).getByRole("rowheader", { name: "HANCHE" })).toBeInTheDocument();
  });

  it("ventile par mission sur toute la portée, sans export du taux global (ST-36)", async () => {
    // Arrange
    const analytique = memoire();
    analytique.lignes = [{ cle: "t-ch", code: "CH", nom: null, libelles: { "fr-CA": "Centre hospitalier", "en-CA": "Hospital centre" },
      periode: null, numerateur: 3, denominateur: 2000, valeur: 1.5 }];
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await screen.findByRole("form", { name: "Taux d'un indicateur" }, { timeout: 5000 });
    await within(formulaire).findByRole("option", { name: "sarm-1000 — SARM nosocomial" });
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Indicateur"), "ind-sarm");
    await saisirPeriode(utilisateur, formulaire);
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Ventiler par"), "MISSION");

    // Act
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Calculer" }));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Taux par Mission de l'installation" });
    expect(within(tableau).getByRole("rowheader", { name: "Centre hospitalier" })).toBeInTheDocument();
    const global = screen.getByRole("region", { name: "sarm-1000 — SARM nosocomial" });
    expect(within(global).getByText("Toute ma portée")).toBeInTheDocument();
    expect(within(global).queryByRole("button", { name: /Exporter/u })).not.toBeInTheDocument();
    expect(analytique.ventilations.at(-1)).toMatchObject({ axe: "MISSION", installationId: "" });
    expect(await violations(container)).toEqual([]);
  });

  it("ventile par unité de soins, nommée par son nom et son code (ST-36 b)", async () => {
    // Arrange
    const analytique = memoire();
    analytique.lignes = [{ cle: "u-urg", code: "URG", nom: "Urgence", libelles: {}, periode: null, numerateur: 2, denominateur: 22,
      valeur: 90.91 }];
    analytique.nonAttribues = 1;
    const { container } = rendreRoute("/analytique/rapports", { analytique });

    // Act
    await calculerVentile("UNITE");

    // Assert
    const tableau = await screen.findByRole("table", { name: "Taux par Unité de soins" });
    expect(within(tableau).getByRole("rowheader", { name: "Urgence (URG)" })).toBeInTheDocument();
    expect(analytique.ventilations.at(-1)).toMatchObject({ axe: "UNITE", installationId: "i-hull" });
    expect(await violations(container)).toEqual([]);
  });

  it("ventile par clientèle avec le libellé du catalogue du tenant (ST-36 b)", async () => {
    // Arrange
    const analytique = memoire();
    analytique.lignes = [{ cle: "c-ped", code: "PED", nom: null, libelles: { "fr-CA": "Pédiatrie", "en-CA": "Pediatrics" }, periode: null,
      numerateur: 2, denominateur: 28, valeur: 71.43 }];

    rendreRoute("/analytique/rapports", { analytique });

    // Act
    await calculerVentile("CLIENTELE");

    // Assert
    const tableau = await screen.findByRole("table", { name: "Taux par Clientèle" });
    expect(within(tableau).getByRole("rowheader", { name: "Pédiatrie" })).toBeInTheDocument();
  });

  it("ventile par tranche d'âge, libellée par ses bornes (ST-36 b)", async () => {
    // Arrange
    const analytique = memoire();
    analytique.lignes = [
      { cle: "018", code: "18-64", nom: null, libelles: {}, periode: null, numerateur: 3, denominateur: 200, valeur: 15 },
      { cle: "065", code: "65+", nom: null, libelles: {}, periode: null, numerateur: 1, denominateur: 400, valeur: 2.5 },
      { cle: "999", code: "inattendu", nom: null, libelles: {}, periode: null, numerateur: 0, denominateur: 0, valeur: null }];
    const { container } = rendreRoute("/analytique/rapports", { analytique });

    // Act
    await calculerVentile("TRANCHE_AGE");

    // Assert
    const tableau = await screen.findByRole("table", { name: "Taux par Tranche d'âge" });
    expect(within(tableau).getAllByRole("rowheader").map((entete) => entete.textContent)).toEqual(["18 à 64 ans", "65 ans et plus",
      "inattendu"]);
    expect(await violations(container)).toEqual([]);
  });

  it("ventile par pathogène avec le libellé de l'organisme (ST-24)", async () => {
    // Arrange
    const analytique = memoire();
    analytique.lignes = [{ cle: "o-1", code: "SARM", nom: null, libelles: { "fr-CA": "SARM", "en-CA": "MRSA" }, periode: null, numerateur: 2,
      denominateur: 200, valeur: 10 }];
    const { container } = rendreRoute("/analytique/rapports", { analytique });

    // Act
    await calculerVentile("PATHOGENE");

    // Assert
    const tableau = await screen.findByRole("table", { name: "Taux par Pathogène" });
    expect(within(tableau).getByRole("rowheader", { name: "SARM" })).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("nomme le médecin et sa période financière", async () => {
    // Arrange
    const analytique = memoire();
    analytique.exercices = [{ id: "exe-1", nom: "2026-2027", periodes: [{ numero: 1, debut: "2026-04-01", fin: "2027-03-31" }] }];
    analytique.lignes = [{ cle: "1", code: "1", nom: null, libelles: {}, periode: { numero: 1, debut: "2026-04-01", fin: "2027-03-31" },
      numerateur: 1, denominateur: 0, valeur: null }];
    rendreRoute("/analytique/rapports", { analytique });

    // Act
    await calculerVentile("PERIODE_FINANCIERE", "2026-2027");

    // Assert
    const tableau = await screen.findByRole("table", { name: "Taux par Période financière" });
    expect(within(tableau).getByRole("rowheader", { name: "Période 1 (du 2026-04-01 au 2027-03-31)" })).toBeInTheDocument();
    expect(analytique.ventilations.at(-1)?.exerciceId).toBe("exe-1");
  });

  it("affiche le médecin par son nom et son code", async () => {
    // Arrange
    const analytique = memoire();
    analytique.lignes = [{ cle: "C|M1", code: "M1", nom: "Tremblay", libelles: {}, periode: null, numerateur: 2, denominateur: 400,
      valeur: 5 }];
    rendreRoute("/analytique/rapports", { analytique });

    // Act
    await calculerVentile("MEDECIN");

    // Assert
    expect(await screen.findByRole("rowheader", { name: "Tremblay (M1)" })).toBeInTheDocument();
    expect(screen.queryByRole("rowheader", { name: /Non attribué/ })).not.toBeInTheDocument();
  });

  it("signale le refus de l'axe médecin sans la permission de ventiler par médecin", async () => {
    // Arrange
    const analytique = memoire();
    analytique.refuserMedecin = true;
    rendreRoute("/analytique/rapports", { analytique });

    // Act
    await calculerVentile("MEDECIN");

    // Assert
    expect(await screen.findByRole("alert")).toBeInTheDocument();
    expect(screen.queryByRole("table", { name: /Taux par/ })).not.toBeInTheDocument();
  });

  it("annonce l'absence de valeur pour l'axe", async () => {
    // Arrange
    const analytique = memoire();
    rendreRoute("/analytique/rapports", { analytique });

    // Act
    await calculerVentile("SPECIALITE");

    // Assert
    expect(await screen.findByText("Aucune valeur pour cet axe sur la période.")).toBeInTheDocument();
  });

  it("exige un exercice pour ventiler par période financière", async () => {
    // Arrange
    const analytique = memoire();
    rendreRoute("/analytique/rapports", { analytique });

    // Act
    await calculerVentile("PERIODE_FINANCIERE");

    // Assert
    expect(await screen.findByRole("alert")).toBeInTheDocument();
    expect(analytique.ventilations).toEqual([]);
  });

  it("pagine les lignes ventilées par dix et garde le décompte des non attribués sur toutes les lignes (ST-58, CA-3)", async () => {
    // Arrange
    const analytique = memoire();
    analytique.lignes = Array.from({ length: 15 }, (_, rang) => ({ cle: `C|S${String(rang + 1)}`, code: `S${String(rang + 1)}`, nom: null,
      libelles: {}, periode: null, numerateur: 1, denominateur: 100, valeur: 10 }));
    analytique.nonAttribues = 4;
    rendreRoute("/analytique/rapports", { analytique });
    await calculerVentile("SPECIALITE");
    const tableau = await screen.findByRole("table", { name: "Taux par Spécialité" });
    const pied = within(tableau).getByRole("row", { name: /Non attribué/ }).textContent;

    // Act
    await userEvent.click(screen.getByRole("button", { name: "Page suivante" }));

    // Assert
    expect(within(tableau).getByRole("rowheader", { name: "Non traduit (S15)" })).toBeInTheDocument();
    expect(within(tableau).queryByRole("rowheader", { name: "Non traduit (S1)" })).toBeNull();
    expect(within(tableau).getByRole("row", { name: /Non attribué/ })).toHaveTextContent(pied);
    expect(pied).toContain("4");
  });
});

describe("PageRapports — taux ventilé croisé avec les périodes (ST-27)", () => {
  const EXERCICE = { id: "exe-1", nom: "2026-2027", periodes: [{ numero: 1, debut: "2026-04-01", fin: "2026-04-28" },
    { numero: 2, debut: "2026-04-29", fin: "2026-05-26" }] };
  const MEDECINE = { cle: "C|MED", code: "MED", nom: null, libelles: { "fr-CA": "Médecine interne" }, periode: null, numerateur: 2,
    denominateur: 400, valeur: 5 };
  const ORL = { cle: "C|ORL", code: "ORL", nom: null, libelles: {}, periode: null, numerateur: 1, denominateur: 0, valeur: null };

  async function croiser(axe: string, exercice: string | null): Promise<void> {
    const utilisateur = userEvent.setup();
    const formulaire = await screen.findByRole("form", { name: "Taux d'un indicateur" }, { timeout: 5000 });
    await within(formulaire).findByRole("option", { name: "sarm-1000 — SARM nosocomial" });
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Indicateur"), "ind-sarm");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Installation"), "i-hull");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Ventiler par"), axe);
    await within(formulaire).findByRole("option", { name: "2026-2027" });
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Exercice financier (ventilation par période)"), exercice ?? "");
    await utilisateur.click(within(formulaire).getByLabelText("Croiser avec les périodes financières de l'exercice"));
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Calculer" }));
  }

  it("croise la spécialité avec chaque période, « aucune donnée » pour une valeur absente d'une période", async () => {
    // Arrange
    const analytique = memoire();
    analytique.exercices = [EXERCICE];
    analytique.lignes = [MEDECINE, ORL];
    analytique.lignesParPeriode = [[MEDECINE]];
    const { container } = rendreRoute("/analytique/rapports", { analytique });

    // Act
    await croiser("SPECIALITE", "2026-2027");

    // Assert
    const tableau = await screen.findByRole("table", { name: /Taux par Spécialité et par période financière/ });
    expect(within(tableau).getByRole("columnheader", { name: "Période 2" })).toBeInTheDocument();
    expect(within(tableau).getByRole("row", { name: "Médecine interne 5 (2 cas) 5 (2 cas) Aucune donnée" })).toBeInTheDocument();
    expect(within(tableau).getByRole("row", { name: "Non traduit (ORL) Non calculable (1 cas) Aucune donnée Aucune donnée" }))
      .toBeInTheDocument();
    expect(within(tableau).getByRole("rowheader", { name: "Taux global" })).toBeInTheDocument();
    expect(screen.getByRole("region", { name: /Taux par Spécialité/ })).toHaveAttribute("tabindex", "0");
    expect(analytique.ventilations.at(-1)?.exerciceId).toBe("exe-1");
    expect(await violations(container)).toEqual([]);
  });

  it("annonce un croisement sans valeur", async () => {
    // Arrange
    const analytique = memoire();
    analytique.exercices = [EXERCICE];
    rendreRoute("/analytique/rapports", { analytique });

    // Act
    await croiser("SPECIALITE", "2026-2027");

    // Assert
    const tableau = await screen.findByRole("table", { name: /Taux par Spécialité et par période financière/ });
    expect(within(tableau).getByText("Aucune valeur pour cet axe sur la période.")).toBeInTheDocument();
  });

  it("refuse de croiser la période financière avec elle-même", async () => {
    // Arrange
    const analytique = memoire();
    analytique.exercices = [EXERCICE];
    rendreRoute("/analytique/rapports", { analytique });

    // Act
    await croiser("PERIODE_FINANCIERE", "2026-2027");

    // Assert
    expect(await screen.findByText(/La période financière ne se croise pas avec elle-même/)).toBeInTheDocument();
    expect(screen.getByRole("alert")).toBeInTheDocument();
  });

  it("exige un exercice pour croiser", async () => {
    // Arrange
    const analytique = memoire();
    analytique.exercices = [EXERCICE];
    rendreRoute("/analytique/rapports", { analytique });

    // Act
    await croiser("SPECIALITE", null);

    // Assert
    expect(await screen.findByText(/Choisissez un exercice financier/)).toBeInTheDocument();
  });

  it("signale un exercice disparu", async () => {
    // Arrange
    const analytique = memoire();
    analytique.exercices = [EXERCICE];
    rendreRoute("/analytique/rapports", { analytique });
    await screen.findByRole("form", { name: "Taux d'un indicateur" }, { timeout: 5000 });
    analytique.exercices = [{ ...EXERCICE, id: "exe-autre" }];

    // Act
    await croiser("SPECIALITE", "2026-2027");

    // Assert
    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });

  it("pagine les rangées croisées par dix sans changer le taux global de l'exercice ni des périodes (ST-58, CA-3)", async () => {
    // Arrange
    const analytique = memoire();
    analytique.exercices = [EXERCICE];
    analytique.lignes = Array.from({ length: 12 }, (_, rang) => ({ ...MEDECINE, cle: `C|S${String(rang + 1)}`, code: `S${String(rang + 1)}`,
      libelles: {} }));
    rendreRoute("/analytique/rapports", { analytique });
    await croiser("SPECIALITE", "2026-2027");
    const tableau = await screen.findByRole("table", { name: /Taux par Spécialité et par période financière/ });
    const global = within(tableau).getByRole("row", { name: /^Taux global/ }).textContent;

    // Act
    await userEvent.click(screen.getByRole("button", { name: "Page suivante" }));

    // Assert
    expect(within(tableau).getByRole("rowheader", { name: "Non traduit (S12)" })).toBeInTheDocument();
    expect(within(tableau).queryByRole("rowheader", { name: "Non traduit (S1)" })).toBeNull();
    expect(within(tableau).getByRole("row", { name: /^Taux global/ })).toHaveTextContent(global);
  });
});
