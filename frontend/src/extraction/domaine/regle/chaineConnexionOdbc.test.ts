import { describe, expect, it } from "vitest";
import { chaineConnexionOdbc } from "./chaineConnexionOdbc";

describe("chaineConnexionOdbc (ST-74, CA-4)", () => {
  it("compose la chaîne du pilote PostgreSQL avec chiffrement exigé", () => {
    // Arrange
    const point = { hote: "bd.exemple.local", port: 5432, base: "pci", schema: "rapports" };

    // Act
    const chaine = chaineConnexionOdbc(point, { nom: "odbc_0123456789abcdef", motDePasse: "Secret-1" });

    // Assert
    expect(chaine).toBe("Driver={PostgreSQL Unicode};Server=bd.exemple.local;Port=5432;Database=pci;Uid=odbc_0123456789abcdef;"
      + "Pwd=Secret-1;SSLMode=require;");
  });
});
