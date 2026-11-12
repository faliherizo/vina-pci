import { describe, expect, it } from "vitest";
import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import { AnalytiqueMemoire } from "./AnalytiqueMemoire";

const FORMULE = { programmeId: "p", etats: [], denominateur: "EXPOSITION", typeExpositionId: "t", multiplicateur: "100" };
const DEMANDE = { indicateurId: "ind-1", installationId: "i", debut: "2026-03-01", fin: "2026-03-31" };

describe("AnalytiqueMemoire (doublure, mêmes refus que l'API)", () => {
  it("ne révise que l'indicateur visé, en nouvelle version", async () => {
    // Arrange
    const memoire = new AnalytiqueMemoire();
    await memoire.creer({ code: "a", libelleFr: "A", libelleEn: "", formule: { ...FORMULE, typeExpositionId: "" } });
    await memoire.creer({ code: "b", libelleFr: "B", libelleEn: "", formule: FORMULE });

    // Act
    await memoire.reviser("ind-1", FORMULE);

    // Assert
    expect(memoire.indicateurs.map((indicateur) => indicateur.version)).toEqual([2, 1]);
    expect(memoire.indicateurs[0]?.formule.typeExpositionId).toBe("t");
  });

  it("refuse les saisies incomplètes par champ", async () => {
    // Arrange
    const memoire = new AnalytiqueMemoire();

    // Act
    const refus = await Promise.allSettled([memoire.creer({ code: "", libelleFr: "", libelleEn: "", formule: FORMULE }),
      memoire.creer({ code: "a", libelleFr: "", libelleEn: "", formule: { ...FORMULE, programmeId: "" } }),
      memoire.reviser("ind-1", { ...FORMULE, denominateur: "" }), memoire.calculer({ ...DEMANDE, installationId: "" }),
      memoire.calculerCourbe({ programmeId: "", installationId: "", debut: "", fin: "", granularite: "" }),
      memoire.exporterCas({ programmeId: "p", installationId: "", debut: "", fin: "", format: "CSV", nominatif: true, motif: " " })]);

    // Assert
    expect(refus.map((resultat) => resultat.status)).toEqual(Array(6).fill("rejected"));
  });

  it("répond 404 pour un indicateur inconnu et mémorise les exports", async () => {
    // Arrange
    const memoire = new AnalytiqueMemoire();

    // Act
    const inconnu = memoire.calculer(DEMANDE);

    // Assert
    await expect(inconnu).rejects.toEqual(new ErreurApi(404, "analytique.indicateur.introuvable"));
    expect((await memoire.exporterResultat(DEMANDE, "DOCX")).nom).toBe("indicateur.docx");
    expect(memoire.exports).toHaveLength(1);
  });
});
