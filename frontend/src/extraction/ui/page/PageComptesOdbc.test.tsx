import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import type { CompteOdbc } from "../../domaine/modele/CompteOdbc";
import { violations } from "../../../test/accessibilite";
import { ComptesOdbcMemoire } from "../../../test/ComptesOdbcMemoire";
import { rendreRoute } from "../../../test/rendu";

const COMPTE: CompteOdbc = { nom: "odbc_00000000000000aa", libelle: "Power BI de la direction", creePar: "pilote-1",
  creeLe: "2026-12-14T14:00:00Z", renouveleLe: null, mode: "MOT_DE_PASSE" };
const AUTRE_COMPTE: CompteOdbc = { ...COMPTE, nom: "odbc_00000000000000bb", libelle: "Tableau de bord PCI" };
const COMPTE_ENTRA: CompteOdbc = { ...COMPTE, nom: "analyste@organisme.ca", libelle: "Power BI de l'analyste", mode: "ENTRA" };

function rendre(comptesOdbc: ComptesOdbcMemoire) {
  return rendreRoute("/analytique/comptes-odbc", { comptesOdbc });
}

async function ouvrirCreation() {
  const utilisateur = userEvent.setup();
  const comptesOdbc = new ComptesOdbcMemoire();
  const rendu = rendre(comptesOdbc);
  await utilisateur.click(await screen.findByRole("button", { name: "Créer un compte ODBC" }));
  return { utilisateur, comptesOdbc, rendu, modale: screen.getByRole("dialog", { name: "Créer un compte ODBC" }) };
}

async function ouvrirRattachement(comptesOdbc = new ComptesOdbcMemoire([], 5, ["ENTRA"])) {
  const utilisateur = userEvent.setup();
  const rendu = rendre(comptesOdbc);
  await utilisateur.click(await screen.findByRole("button", { name: "Rattacher une identité Entra ID" }));
  return { utilisateur, comptesOdbc, rendu, modale: screen.getByRole("dialog", { name: "Rattacher une identité Entra ID" }) };
}

describe("PageComptesOdbc (ST-74, ADR 0064)", () => {
  it("liste les comptes actifs et le point d'accès, sans violation", async () => {
    // Act
    const { container } = rendre(new ComptesOdbcMemoire([COMPTE]));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Comptes ODBC actifs" });
    expect(within(tableau).getByRole("rowheader", { name: "Power BI de la direction" })).toBeInTheDocument();
    expect(within(tableau).getByText("Jamais")).toBeInTheDocument();
    expect(screen.getByText("bd.exemple.local")).toBeInTheDocument();
    expect(screen.getByText("rapports")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("annonce l'absence de compte", async () => {
    // Act
    rendre(new ComptesOdbcMemoire());

    // Assert
    expect(await screen.findByText("Aucun compte ODBC actif.")).toBeInTheDocument();
  });

  it("empêche de dépasser le plafond et l'explique", async () => {
    // Act
    rendre(new ComptesOdbcMemoire([COMPTE], 1));

    // Assert
    expect(await screen.findByRole("button", { name: "Créer un compte ODBC" })).toBeDisabled();
    expect(screen.getByText(/détient déjà 1 comptes actifs/)).toBeInTheDocument();
  });

  it("dit quoi corriger quand le libellé manque, sans violation", async () => {
    // Arrange
    const { utilisateur, modale, rendu } = await ouvrirCreation();

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Créer le compte" }));

    // Assert
    expect(within(modale).getByLabelText("Libellé du compte")).toHaveAttribute("aria-invalid", "true");
    expect(await violations(rendu.container)).toEqual([]);
  });

  it("montre les identifiants une seule fois avec la chaîne de connexion, sans violation", async () => {
    // Arrange
    const { utilisateur, modale, rendu } = await ouvrirCreation();
    await utilisateur.type(within(modale).getByLabelText("Libellé du compte"), "Excel de la PCI");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Créer le compte" }));

    // Assert
    expect(await within(modale).findByLabelText("Mot de passe")).toHaveValue("Mot-de-passe-1");
    expect(within(modale).getByLabelText("Nom de connexion")).toHaveValue("odbc_0000000000000001");
    expect(within(modale).getByLabelText("Chaîne de connexion ODBC")).toHaveDisplayValue(/Uid=odbc_0000000000000001;Pwd=Mot-de-passe-1;/);
    expect(within(modale).getByRole("status")).toHaveTextContent("ne sera plus jamais affiché");
    expect(await violations(rendu.container)).toEqual([]);
  });

  it("efface le mot de passe à la fermeture et liste le compte créé", async () => {
    // Arrange
    const { utilisateur, modale } = await ouvrirCreation();
    await utilisateur.type(within(modale).getByLabelText("Libellé du compte"), "Excel de la PCI");
    await utilisateur.click(within(modale).getByRole("button", { name: "Créer le compte" }));
    await within(modale).findByLabelText("Mot de passe");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Fermer" }));

    // Assert
    expect(await screen.findByRole("rowheader", { name: "Excel de la PCI" })).toBeInTheDocument();
    expect(screen.queryByDisplayValue("Mot-de-passe-1")).not.toBeInTheDocument();
  });

  it("renouvelle le mot de passe après confirmation, sans violation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendre(new ComptesOdbcMemoire([COMPTE]));
    await utilisateur.click(await screen.findByRole("button", { name: "Renouveler le mot de passe : Power BI de la direction" }));
    const modale = screen.getByRole("dialog", { name: "Renouveler le mot de passe" });

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Renouveler le mot de passe" }));

    // Assert
    expect(await within(modale).findByLabelText("Mot de passe")).toHaveValue("Mot-de-passe-1");
    expect(await violations(container)).toEqual([]);
  });

  it("révoque un compte après confirmation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendre(new ComptesOdbcMemoire([COMPTE]));
    await utilisateur.click(await screen.findByRole("button", { name: "Révoquer : Power BI de la direction" }));
    const modale = screen.getByRole("dialog", { name: "Révoquer le compte ODBC" });

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Confirmer la révocation" }));

    // Assert
    expect(await screen.findByText("Aucun compte ODBC actif.")).toBeInTheDocument();
  });

  it("dit pourquoi une révocation échoue", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const comptesOdbc = new ComptesOdbcMemoire([COMPTE]);
    rendre(comptesOdbc);
    await utilisateur.click(await screen.findByRole("button", { name: "Révoquer : Power BI de la direction" }));
    comptesOdbc.comptes = [];

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Confirmer la révocation" }));

    // Assert
    expect(await screen.findByText("Compte ODBC introuvable.")).toBeInTheDocument();
  });

  it("dit pourquoi un renouvellement échoue", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const comptesOdbc = new ComptesOdbcMemoire([COMPTE]);
    rendre(comptesOdbc);
    await utilisateur.click(await screen.findByRole("button", { name: "Renouveler le mot de passe : Power BI de la direction" }));
    comptesOdbc.comptes = [];

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Renouveler le mot de passe" }));

    // Assert
    expect(await screen.findByText("Compte ODBC introuvable.")).toBeInTheDocument();
  });

  it("efface le nouveau mot de passe à la fermeture sans toucher aux autres comptes", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendre(new ComptesOdbcMemoire([COMPTE, AUTRE_COMPTE]));
    await utilisateur.click(await screen.findByRole("button", { name: "Renouveler le mot de passe : Power BI de la direction" }));
    const modale = screen.getByRole("dialog", { name: "Renouveler le mot de passe" });
    await utilisateur.click(within(modale).getByRole("button", { name: "Renouveler le mot de passe" }));
    await within(modale).findByLabelText("Mot de passe");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Fermer" }));

    // Assert
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    expect(screen.queryByDisplayValue("Mot-de-passe-1")).not.toBeInTheDocument();
    expect(screen.getByRole("rowheader", { name: "Tableau de bord PCI" })).toBeInTheDocument();
  });

  it("referme la révocation sans révoquer", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendre(new ComptesOdbcMemoire([COMPTE]));
    await utilisateur.click(await screen.findByRole("button", { name: "Révoquer : Power BI de la direction" }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog", { name: "Révoquer le compte ODBC" })).getByRole("button", { name: "Fermer" }));

    // Assert
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    expect(screen.getByRole("rowheader", { name: "Power BI de la direction" })).toBeInTheDocument();
  });

  it("n'offre que le rattachement Entra quand l'installation est sur Azure SQL (ST-77)", async () => {
    // Act
    rendre(new ComptesOdbcMemoire([], 5, ["ENTRA"]));

    // Assert
    expect(await screen.findByRole("button", { name: "Rattacher une identité Entra ID" })).toBeEnabled();
    expect(screen.queryByRole("button", { name: "Créer un compte ODBC" })).not.toBeInTheDocument();
  });

  it("n'offre ni rotation ni mot de passe pour un compte Entra, mais sa révocation (ST-77)", async () => {
    // Act
    rendre(new ComptesOdbcMemoire([COMPTE, COMPTE_ENTRA], 5, ["MOT_DE_PASSE", "ENTRA"]));

    // Assert
    const ligne = (await screen.findByRole("rowheader", { name: "Power BI de l'analyste" })).closest("tr");
    expect(ligne).not.toBeNull();
    const cellules = within(ligne as HTMLElement);
    expect(cellules.getByText("Entra ID")).toBeInTheDocument();
    expect(cellules.queryByRole("button", { name: /Renouveler/ })).not.toBeInTheDocument();
    expect(cellules.getByRole("button", { name: "Révoquer : Power BI de l'analyste" })).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Renouveler le mot de passe : Power BI de la direction" })).toBeInTheDocument();
  });

  it("dit quoi corriger quand l'identité Entra est hors motif, sans violation (ST-77)", async () => {
    // Arrange
    const { utilisateur, modale, rendu } = await ouvrirRattachement();
    await utilisateur.type(within(modale).getByLabelText("Identité Entra ID"), "analyste");
    await utilisateur.type(within(modale).getByLabelText("Libellé du compte"), "Power BI");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Rattacher l'identité" }));

    // Assert
    expect(within(modale).getByLabelText("Identité Entra ID")).toHaveAttribute("aria-invalid", "true");
    expect(within(modale).getByText(/nom d'utilisateur principal, par exemple/)).toBeInTheDocument();
    expect(await violations(rendu.container)).toEqual([]);
  });

  it("rattache l'identité et donne la connexion Entra sans mot de passe, sans violation (ST-77)", async () => {
    // Arrange
    const { utilisateur, modale, rendu, comptesOdbc } = await ouvrirRattachement();
    await utilisateur.type(within(modale).getByLabelText("Identité Entra ID"), "analyste@organisme.ca");
    await utilisateur.type(within(modale).getByLabelText("Libellé du compte"), "Power BI de l'analyste");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Rattacher l'identité" }));

    // Assert
    expect(await within(modale).findByRole("status")).toHaveTextContent("analyste@organisme.ca peut maintenant lire les rapports");
    expect(within(modale).getByLabelText("Chaîne de connexion ODBC")).toHaveDisplayValue(/Authentication=ActiveDirectoryInteractive;/);
    expect(within(modale).queryByLabelText("Mot de passe")).not.toBeInTheDocument();
    expect(comptesOdbc.comptes).toEqual([expect.objectContaining({ nom: "analyste@organisme.ca", mode: "ENTRA" })]);
    expect(await violations(rendu.container)).toEqual([]);
  });

  it("dit pourquoi une identité déjà rattachée est refusée (ST-77)", async () => {
    // Arrange
    const { utilisateur, modale } = await ouvrirRattachement(new ComptesOdbcMemoire([COMPTE_ENTRA], 5, ["ENTRA"]));
    await utilisateur.type(within(modale).getByLabelText("Identité Entra ID"), "analyste@organisme.ca");
    await utilisateur.type(within(modale).getByLabelText("Libellé du compte"), "Doublon");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Rattacher l'identité" }));

    // Assert
    expect(await within(modale).findByText("Cette identité Entra a déjà un compte ODBC dans la plateforme.")).toBeInTheDocument();
  });

  it("referme le rattachement sans rien rattacher (ST-77)", async () => {
    // Arrange
    const { utilisateur, modale, comptesOdbc } = await ouvrirRattachement();

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Fermer" }));

    // Assert
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    expect(comptesOdbc.comptes).toEqual([]);
  });
});
