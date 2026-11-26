import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { AnalytiqueGatewayHttp } from "./AnalytiqueGatewayHttp";

const INDICATEUR = { id: "ind-1", code: "sarm-1000", libelles: { "fr-CA": "SARM" }, programmeId: "p", etats: ["e"],
  denominateur: "PATIENTS_JOURS", multiplicateur: 1000, version: 1 };
const GLOBAL = { indicateur: INDICATEUR, installationId: "i", debut: "2026-03-01", fin: "2026-03-31", numerateur: 5, denominateur: 1000,
  valeur: 5 };
const VENTILATION = "/api/v1/analytique/indicateurs/ind-1/resultat/ventilation";

function gateway() {
  const http = new ClientHttpFactice({
    [`${VENTILATION}?installationId=i&debut=2026-03-01&fin=2026-03-31&axe=MEDECIN`]: () => ({ global: GLOBAL, axe: "MEDECIN",
      lignes: [{ cle: "C|M1", code: "M1", nom: "Tremblay", libelles: {}, numerateur: 2, denominateur: 400, valeur: 5 },
        { cle: "C|M2", code: "M2", numerateur: 3, denominateur: 0 }], nonAttribues: 1 }),
    [`${VENTILATION}?installationId=i&axe=PERIODE_FINANCIERE&exerciceId=x`]: () => ({ global: GLOBAL, axe: "PERIODE_FINANCIERE",
      lignes: [{ cle: "1", code: "1", periode: { numero: 1, debut: "2026-04-01", fin: "2026-04-28" }, numerateur: 1, denominateur: 0 }],
      nonAttribues: 0 }),
    [`${VENTILATION}/periodes?installationId=i&axe=SPECIALITE&exerciceId=x`]: () => ({ exercice: { global: GLOBAL, axe: "SPECIALITE",
      lignes: [{ cle: "C|MED", code: "MED", numerateur: 2, denominateur: 400, valeur: 5 }], nonAttribues: 0 },
    periodes: [{ periode: { numero: 1, debut: "2026-04-01", fin: "2026-04-28" }, ventilation: { global: GLOBAL, axe: "SPECIALITE",
      lignes: [], nonAttribues: 1 } }] }),
    "/api/v1/analytique/exercices": () => [{ id: "x", nom: "2026-2027", periodes: [{ numero: 1, debut: "2026-04-01", fin: "2027-03-31" }] }],
    "/api/v1/analytique/exercices/generation?strategie=MENSUELLE&debut=2026-04-01": () => [{ numero: 1, debut: "2026-04-01",
      fin: "2026-04-30" }],
  });
  return { http, analytique: new AnalytiqueGatewayHttp(http) };
}

describe("AnalytiqueGatewayHttp — ventilation et calendrier (ST-16 b)", () => {
  it("ventile par médecin sur la période saisie et complète les champs absents", async () => {
    // Arrange
    const { analytique } = gateway();

    // Act
    const ventile = await analytique.ventiler({ indicateurId: "ind-1", installationId: "i", debut: "2026-03-01", fin: "2026-03-31",
      axe: "MEDECIN", exerciceId: "" });

    // Assert
    expect(ventile.nonAttribues).toBe(1);
    expect(ventile.lignes[1]).toEqual({ cle: "C|M2", code: "M2", nom: null, libelles: {}, periode: null, numerateur: 3, denominateur: 0,
      valeur: null });
    expect(ventile.global.valeur).toBe(5);
  });

  it("ventile par période d'un exercice sans transmettre la période saisie", async () => {
    // Arrange
    const { analytique } = gateway();

    // Act
    const ventile = await analytique.ventiler({ indicateurId: "ind-1", installationId: "i", debut: "2026-03-01", fin: "2026-03-31",
      axe: "PERIODE_FINANCIERE", exerciceId: "x" });

    // Assert
    expect(ventile.lignes[0]?.periode).toEqual({ numero: 1, debut: "2026-04-01", fin: "2026-04-28" });
  });

  it("croise l'axe avec les périodes de l'exercice sans transmettre la période saisie (ST-27)", async () => {
    // Arrange
    const { analytique } = gateway();

    // Act
    const croisement = await analytique.ventilerParPeriode({ indicateurId: "ind-1", installationId: "i", debut: "2026-03-01",
      fin: "2026-03-31", axe: "SPECIALITE", exerciceId: "x" });

    // Assert
    expect(croisement.exercice.lignes[0]).toMatchObject({ cle: "C|MED", nom: null, periode: null, valeur: 5 });
    expect(croisement.periodes[0]?.periode.numero).toBe(1);
    expect(croisement.periodes[0]?.ventilation.nonAttribues).toBe(1);
  });

  it("lit les exercices et propose des périodes", async () => {
    // Arrange
    const { analytique } = gateway();

    // Act
    const exercices = await analytique.listerExercices();

    // Assert
    expect(exercices.map((exercice) => exercice.nom)).toEqual(["2026-2027"]);
    expect(await analytique.genererPeriodes("MENSUELLE", "2026-04-01")).toHaveLength(1);
  });

  it("enregistre un exercice sans les bornes ni le nom laissés vides", async () => {
    // Arrange
    const { http, analytique } = gateway();

    // Act
    await analytique.definirExercice({ nom: "", periodes: [{ debut: "2026-04-01", fin: "" }] });

    // Assert
    expect(http.appels.at(-1)?.corps).toEqual({ periodes: [{ debut: "2026-04-01" }] });
  });

  it("transmet le nom saisi de l'exercice", async () => {
    // Arrange
    const { http, analytique } = gateway();

    // Act
    await analytique.definirExercice({ nom: "2026-2027", periodes: [{ debut: "2026-04-01", fin: "2027-03-31" }] });

    // Assert
    expect(http.appels.at(-1)?.corps).toEqual({ nom: "2026-2027", periodes: [{ debut: "2026-04-01", fin: "2027-03-31" }] });
  });
});
