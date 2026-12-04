import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { AnalytiqueGatewayHttp } from "./AnalytiqueGatewayHttp";

const INDICATEUR = { id: "ind/1", code: "sarm-1000", libelles: { "fr-CA": "SARM" }, programmeId: "p", etats: ["e"],
  denominateur: "PATIENTS_JOURS", multiplicateur: 1000, version: 2 };
const RESULTAT = "/api/v1/analytique/indicateurs/ind%2F1/resultat";

function gateway() {
  const http = new ClientHttpFactice({
    "/api/v1/analytique/indicateurs": () => [INDICATEUR, { ...INDICATEUR, id: "ind-2", denominateur: "EXPOSITION", typeExpositionId: "t" }],
    "/api/v1/analytique/indicateurs/ind%2F1/revision": () => undefined,
    [`${RESULTAT}?installationId=i&debut=2026-03-01&fin=2026-03-31`]: () => ({ indicateur: INDICATEUR, installationId: "i",
      debut: "2026-03-01", fin: "2026-03-31", numerateur: 2, denominateur: 22, valeur: 90.91 }),
    [`${RESULTAT}?installationId=i`]: () => ({ indicateur: INDICATEUR, installationId: "i", debut: "", fin: "", numerateur: 0,
      denominateur: 0 }),
    [`${RESULTAT}/export?installationId=i&debut=2026-03-01&fin=2026-03-31&format=XLSX`]: () => "classeur",
    "/api/v1/analytique/courbe?programmeId=p&debut=2026-03-01&fin=2026-03-31&granularite=SEMAINE": () => ({ programmeId: "p",
      granularite: "SEMAINE", points: [{ debut: "2026-03-01", cas: 1 }], ventilation: [] }),
    "/api/v1/analytique/exports/cas": () => "liste",
    "/api/v1/analytique/parametres": () => ({ programmes: [], etats: [], typesExposition: [] }),
    "/api/v1/analytique/tranches-age": () => ({ bornes: [0, 18, 65] }),
    "/api/v1/installations": () => [{ id: "i", code: "HULL", nom: "Hull", estActive: true }, { id: "x", code: "X", nom: "X", estActive: false }],
  });
  return { http, analytique: new AnalytiqueGatewayHttp(http) };
}

const FORMULE = { programmeId: "p", etats: [], denominateur: "PATIENTS_JOURS", typeExpositionId: "", multiplicateur: "1000" };

describe("AnalytiqueGatewayHttp", () => {
  it("lit les indicateurs et leur type d'exposition éventuel", async () => {
    // Arrange
    const { analytique } = gateway();

    // Act
    const indicateurs = await analytique.listerIndicateurs();

    // Assert
    expect(indicateurs.map((indicateur) => indicateur.formule.typeExpositionId)).toEqual([null, "t"]);
    expect(indicateurs[0]?.version).toBe(2);
  });

  it("crée un indicateur sans champ vide et convertit le multiplicateur", async () => {
    // Arrange
    const { http, analytique } = gateway();
    http.appels.length = 0;

    // Act
    await Promise.all([
      analytique.creer({ code: "sarm-1000", libelleFr: "SARM", libelleEn: " ", formule: FORMULE }),
      analytique.creer({ code: "", libelleFr: "", libelleEn: "MRSA", formule: { ...FORMULE, programmeId: "", multiplicateur: "mille" } })]);

    // Assert
    expect(http.appels.map((appel) => appel.corps)).toEqual([
      { code: "sarm-1000", libelles: { "fr-CA": "SARM" }, formule: { programmeId: "p", etats: [], denominateur: "PATIENTS_JOURS",
        multiplicateur: 1000 } },
      { libelles: { "en-CA": "MRSA" }, formule: { etats: [], denominateur: "PATIENTS_JOURS" } }]);
  });

  it("révise la formule d'un indicateur", async () => {
    // Arrange
    const { http, analytique } = gateway();

    // Act
    await analytique.reviser("ind/1", { ...FORMULE, denominateur: "EXPOSITION", typeExpositionId: "t" });

    // Assert
    expect(http.appels.at(-1)?.corps).toEqual({ programmeId: "p", etats: [], denominateur: "EXPOSITION", typeExpositionId: "t",
      multiplicateur: 1000 });
  });

  it("calcule un résultat en n'envoyant que les champs saisis", async () => {
    // Arrange
    const { analytique } = gateway();

    // Act
    const resultats = await Promise.all([
      analytique.calculer({ indicateurId: "ind/1", installationId: "i", debut: "2026-03-01", fin: "2026-03-31" }),
      analytique.calculer({ indicateurId: "ind/1", installationId: "i", debut: "", fin: "" })]);

    // Assert
    expect(resultats.map((resultat) => resultat.valeur)).toEqual([90.91, null]);
  });

  it("exporte un résultat, trace la courbe et exporte la liste des cas", async () => {
    // Arrange
    const { http, analytique } = gateway();
    const demande = { indicateurId: "ind/1", installationId: "i", debut: "2026-03-01", fin: "2026-03-31" };

    // Act
    const [classeur, courbe, liste] = await Promise.all([analytique.exporterResultat(demande, "XLSX"),
      analytique.calculerCourbe({ programmeId: "p", installationId: "", debut: "2026-03-01", fin: "2026-03-31", granularite: "SEMAINE" }),
      analytique.exporterCas({ programmeId: "p", installationId: "", debut: "2026-03-01", fin: "2026-03-31", format: "CSV", nominatif: false,
        motif: "" })]);

    // Assert
    expect(await classeur.contenu.text()).toBe("classeur");
    expect(courbe.granularite).toBe("SEMAINE");
    expect(await liste.contenu.text()).toBe("liste");
    expect(http.appels.at(-1)?.corps).toEqual({ programmeId: "p", debut: "2026-03-01", fin: "2026-03-31", format: "CSV", nominatif: false });
  });

  it("lit les paramètres et les installations actives", async () => {
    // Arrange
    const { analytique } = gateway();

    // Act
    const [parametres, installations] = await Promise.all([analytique.lireParametres(), analytique.listerInstallations()]);

    // Assert
    expect(parametres.programmes).toEqual([]);
    expect(installations).toEqual([{ id: "i", code: "HULL", nom: "Hull" }]);
  });

  it("lit puis remplace les tranches d'âge du tenant (ST-36 b)", async () => {
    // Arrange
    const { http, analytique } = gateway();
    const bornes = await analytique.lireTranchesAge();
    http.appels.length = 0;

    // Act
    await analytique.definirTranchesAge([...bornes, 80]);

    // Assert
    expect(bornes).toEqual([0, 18, 65]);
    expect(http.appels).toEqual([expect.objectContaining({ chemin: "/api/v1/analytique/tranches-age", corps: { bornes: [0, 18, 65, 80] } })]);
  });
});
