import { renderHook } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { useOrganisationGateway } from "../organisation/application/cas-utilisation/useOrganisationGateway";
import { usePatientGateway } from "../patient/application/cas-utilisation/usePatientGateway";
import { useCataloguesGateway } from "../referentiel/application/cas-utilisation/useCataloguesGateway";
import { useTypesIdentifiantGateway } from "../referentiel/application/cas-utilisation/useTypesIdentifiantGateway";
import { useSession } from "../commun/application/cas-utilisation/useSession";

describe("contextes de composition", () => {
  it.each([["session", useSession], ["patients", usePatientGateway], ["types d'identifiant", useTypesIdentifiantGateway],
    ["organisation", useOrganisationGateway], ["catalogues", useCataloguesGateway]])(
    "signale l'absence du fournisseur %s", (_nom, crochet: () => unknown) => {
      // Act & Assert
      expect(() => renderHook(crochet)).toThrow(/absent/);
    });
});
