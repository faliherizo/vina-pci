import { describe, expect, it } from "vitest";
import { estOuvertAuxReponses, niveauDeService, prioriteSaisie, statutsFinauxPossibles } from "./priorites";

describe("priorités de l'annexe 5 (ST-68, CA-2)", () => {
  it.each([
    ["P1", { valeur: 4, unite: "heures" }, { valeur: 1, unite: "joursOuvrables" }],
    ["P2", { valeur: 1, unite: "joursOuvrables" }, { valeur: 2, unite: "joursOuvrables" }],
    ["P3", { valeur: 2, unite: "joursOuvrables" }, { valeur: 4, unite: "joursOuvrables" }],
    ["P4", { valeur: 5, unite: "joursOuvrables" }, { valeur: 10, unite: "joursOuvrables" }],
  ] as const)("donne à %s les délais de prise en charge et de résolution du contrat", (priorite, priseEnCharge, resolution) => {
    // Act
    const niveau = niveauDeService(priorite);

    // Assert
    expect(niveau).toEqual({ priseEnCharge, resolution });
  });

  it.each([["P3", "P3"], ["", null], ["P5", null]] as const)("lit la priorité saisie « %s »", (valeur, attendue) => {
    // Act
    const priorite = prioriteSaisie(valeur);

    // Assert
    expect(priorite).toBe(attendue);
  });

  it.each([["NOUVEAU", true], ["RESOLU", true], ["FERME", false]] as const)("ouvre aux réponses un billet %s : %s", (statut, attendu) => {
    // Act
    const estOuvert = estOuvertAuxReponses(statut);

    // Assert
    expect(estOuvert).toBe(attendu);
  });

  it.each([["PRIS_EN_CHARGE", ["RESOLU", "FERME"]], ["RESOLU", ["FERME"]], ["FERME", []]] as const)(
    "propose depuis %s les statuts %j", (statut, attendus) => {
      // Act
      const possibles = statutsFinauxPossibles(statut);

      // Assert
      expect(possibles).toEqual(attendus);
    });
});
