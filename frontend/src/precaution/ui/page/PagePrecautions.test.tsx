import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { violations } from "../../../test/accessibilite";
import { PARAMETRES_VIDES, PrecautionMemoire } from "../../../test/PrecautionMemoire";
import { rendreRoute } from "../../../test/rendu";

const CHEMIN = "/administration/precautions";
const CATALOGUES = [{ id: "k-types", code: "type-precaution", libelles: { "fr-CA": "Types de précaution", "en-CA": "Types" } },
  { id: "k-motifs", code: "motif", libelles: { "fr-CA": "Motifs" } }];

function modale(): HTMLElement {
  return screen.getByRole("dialog");
}

describe("PagePrecautions", () => {
  it("indique qu'aucun catalogue n'est encore désigné", async () => {
    // Act
    const { container } = rendreRoute(CHEMIN, { precaution: new PrecautionMemoire({ ...PARAMETRES_VIDES, catalogues: CATALOGUES }) });

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Paramètres des précautions" })).toBeInTheDocument();
    expect(await screen.findAllByText("Aucun")).toHaveLength(3);
    expect(await violations(container)).toEqual([]);
  });

  it("désigne les catalogues dans la modale (CA-7)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const precaution = new PrecautionMemoire({ ...PARAMETRES_VIDES, catalogues: CATALOGUES });
    const { container } = rendreRoute(CHEMIN, { precaution });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier les paramètres" }));
    expect(await violations(container)).toEqual([]);
    await utilisateur.selectOptions(within(modale()).getByLabelText("Catalogue des types de précaution"),
      "type-precaution — Types de précaution");
    await utilisateur.selectOptions(within(modale()).getByLabelText("Catalogue des motifs"), "motif — Motifs");

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Enregistrer les paramètres" }));

    // Assert
    await waitFor(() => { expect(screen.queryByRole("dialog")).not.toBeInTheDocument(); });
    expect(precaution.parametres).toMatchObject({ catalogueTypesId: "k-types", catalogueMotifsId: "k-motifs",
      catalogueMotifsLeveeId: null });
    expect(await screen.findByText("type-precaution — Types de précaution")).toBeInTheDocument();
  });

  it("préremplit la modale avec les désignations en vigueur", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute(CHEMIN, { precaution: new PrecautionMemoire({ ...PARAMETRES_VIDES, catalogues: CATALOGUES,
      catalogueMotifsId: "k-motifs" }) });

    // Act
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier les paramètres" }));

    // Assert
    expect(within(modale()).getByLabelText("Catalogue des motifs")).toHaveValue("k-motifs");
    expect(within(modale()).getByLabelText("Catalogue des types de précaution")).toHaveValue("");
  });

  it("annonce un refus de lecture des paramètres", async () => {
    // Arrange
    const precaution = new PrecautionMemoire();
    precaution.lireParametres = () => Promise.reject(new ErreurApi(403, "commun.securite.acces-refuse"));

    // Act
    rendreRoute(CHEMIN, { precaution });

    // Assert
    expect(await screen.findByRole("alert")).toHaveTextContent("Vous n'avez pas la permission pour cette action.");
  });

  it("annonce un refus de la désignation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const precaution = new PrecautionMemoire({ ...PARAMETRES_VIDES, catalogues: CATALOGUES });
    precaution.designer = () => Promise.reject(new ErreurApi(400, "commun.validation.invalide",
      [{ champ: "catalogueTypesId", code: "precaution.parametres.catalogue-inconnu" }]));
    rendreRoute(CHEMIN, { precaution, langue: "en-CA" });
    await utilisateur.click(await screen.findByRole("button", { name: "Edit settings" }));

    // Act
    await utilisateur.click(within(modale()).getByRole("button", { name: "Save settings" }));

    // Assert
    expect(await within(modale()).findByText("Choose a catalogue of your organization.")).toBeInTheDocument();
  });
});
