import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, describe, expect, it, vi } from "vitest";
import { violations } from "../../../test/accessibilite";
import { ConnexionMemoire, jetonDeTest } from "../../../test/ConnexionMemoire";
import { FournisseurIdentiteMemoire } from "../../../test/FournisseurIdentiteMemoire";
import { rendreRoute } from "../../../test/rendu";
import { sessionOnglet } from "../../../test/sessionOnglet";

const ATTENTE = { timeout: 5000 };
const CIBLE = { emetteur: "https://login.exemple.test/a/v2.0", client: "client-a", etendue: "api://a/acces_application" };

function retour(connexion: ConnexionMemoire) {
  const identite = new FournisseurIdentiteMemoire();
  identite.jetonEchange = jetonDeTest({ iss: CIBLE.emetteur, exp: 4_102_444_800 });
  identite.retour = "/patients";
  return rendreRoute("/connexion/organisation?code=c-1&state=e-1", { session: sessionOnglet(""), connexion, fournisseurIdentite: identite });
}

describe("Connexion par le lien direct d'une organisation (MT-12 a)", () => {
  afterEach(() => { vi.unstubAllGlobals(); });

  it("redirige vers le fournisseur de l'organisation avec son étendue d'API", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    vi.stubGlobal("location", { assign: vi.fn(), origin: "http://localhost" });
    const connexion = new ConnexionMemoire();
    connexion.organisationsConnues = [{ code: "cisss", nom: "CISSS de l'Outaouais", cible: CIBLE }];
    const identite = new FournisseurIdentiteMemoire();
    const { container } = rendreRoute("/connexion?organisation=cisss&retour=%2Falertes", { session: sessionOnglet(""), connexion,
      fournisseurIdentite: identite });
    const bouton = await screen.findByRole("button", { name: "Se connecter avec le compte de l'organisation" }, ATTENTE);
    expect(screen.getByRole("heading", { level: 2, name: "CISSS de l'Outaouais" })).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);

    // Act
    await utilisateur.click(bouton);

    // Assert
    expect(identite.cibles).toEqual([CIBLE]);
    expect(identite.demandes).toEqual(["/alertes"]);
  });

  it("servie depuis le sous-domaine d'une organisation, propose son fournisseur sans lien direct (ST-64)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    vi.stubGlobal("location", { assign: vi.fn() });
    const connexion = new ConnexionMemoire();
    connexion.organisationsConnues = [{ code: "cisss", nom: "CISSS de l'Outaouais", cible: CIBLE }];
    const identite = new FournisseurIdentiteMemoire();
    identite.organisationAdresse = "cisss";
    const { container } = rendreRoute("/connexion", { session: sessionOnglet(""), connexion, fournisseurIdentite: identite });
    const bouton = await screen.findByRole("button", { name: "Se connecter avec le compte de l'organisation" }, ATTENTE);

    // Act
    await utilisateur.click(bouton);

    // Assert
    expect(identite.cibles).toEqual([CIBLE]);
    expect(await violations(container)).toEqual([]);
  });

  it("préfère le lien direct d'une autre organisation au sous-domaine (ST-64)", async () => {
    // Arrange
    const connexion = new ConnexionMemoire();
    connexion.organisationsConnues = [{ code: "cisss", nom: "CISSS de l'Outaouais", cible: CIBLE },
      { code: "autre", nom: "Autre organisation", cible: CIBLE }];
    const identite = new FournisseurIdentiteMemoire();
    identite.organisationAdresse = "cisss";

    // Act
    rendreRoute("/connexion?organisation=autre", { session: sessionOnglet(""), connexion, fournisseurIdentite: identite });

    // Assert
    expect(await screen.findByRole("heading", { level: 2, name: "Autre organisation" }, ATTENTE)).toBeInTheDocument();
    expect(screen.queryByRole("heading", { level: 2, name: "CISSS de l'Outaouais" })).not.toBeInTheDocument();
  });

  it("répond de même à un code inconnu, sans rien proposer", async () => {
    // Act
    rendreRoute("/connexion?organisation=inconnue", { session: sessionOnglet(""), connexion: new ConnexionMemoire(),
      fournisseurIdentite: new FournisseurIdentiteMemoire() });

    // Assert
    expect(await screen.findByRole("alert", undefined, ATTENTE)).toHaveTextContent("Organisation introuvable");
    expect(screen.queryByRole("button", { name: "Se connecter avec le compte de l'organisation" })).not.toBeInTheDocument();
  });

  it("dit à une personne sans compte qu'elle n'a accès à rien, puis la rattache par invitation (CA-4, CA-8)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const connexion = new ConnexionMemoire();
    connexion.estCompteRattache = false;
    const { container } = retour(connexion);
    const formulaire = await screen.findByRole("heading", { name: "Aucun compte dans l'application" }, ATTENTE);
    expect(await violations(container)).toEqual([]);
    await utilisateur.type(screen.getByLabelText("Code d'invitation"), "perime");
    await utilisateur.click(screen.getByRole("button", { name: "Utiliser l'invitation" }));
    expect(await screen.findByText(/Invitation invalide, déjà utilisée ou expirée/u)).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
    await utilisateur.clear(screen.getByLabelText("Code d'invitation"));
    await utilisateur.type(screen.getByLabelText("Code d'invitation"), " valide ");

    // Act
    await utilisateur.click(within(formulaire.closest("section") ?? document.body).getByRole("button", { name: "Utiliser l'invitation" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Recherche de patients" }, ATTENTE)).toBeInTheDocument();
    expect(connexion.codesInvitation).toEqual(["perime", "valide"]);
  });

  it("ouvre directement la page demandée pour une personne rattachée", async () => {
    // Act
    retour(new ConnexionMemoire());

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Recherche de patients" }, ATTENTE)).toBeInTheDocument();
  });

  it("propose les seules organisations visibles, puis mène au lien direct de celle choisie (MT-12 b, CA-5, CA-6)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const connexion = new ConnexionMemoire();
    connexion.organisationsConnues = [{ code: "cisss", nom: "CISSS de l'Outaouais", cible: CIBLE },
      { code: "masquee", nom: "Organisation masquée", cible: CIBLE }];
    connexion.visibles = ["cisss"];
    const { container } = rendreRoute("/connexion?retour=%2Falertes", { session: sessionOnglet(""), connexion,
      fournisseurIdentite: new FournisseurIdentiteMemoire() });
    const liste = await screen.findByLabelText("Organisation", {}, ATTENTE);
    expect(within(liste).queryByRole("option", { name: "Organisation masquée" })).not.toBeInTheDocument();
    await utilisateur.click(screen.getByRole("button", { name: "Continuer" }));
    expect(await violations(container)).toEqual([]);
    await utilisateur.selectOptions(liste, "CISSS de l'Outaouais");

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Continuer" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 2, name: "CISSS de l'Outaouais" }, ATTENTE)).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("ne propose aucune liste quand aucune organisation n'est visible", async () => {
    // Act
    rendreRoute("/connexion", { session: sessionOnglet(""), connexion: new ConnexionMemoire(), fournisseurIdentite: new FournisseurIdentiteMemoire() });

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Connexion" }, ATTENTE)).toBeInTheDocument();
    expect(screen.queryByLabelText("Organisation")).not.toBeInTheDocument();
  });

  it("annonce un fournisseur injoignable et permet de réessayer", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const connexion = new ConnexionMemoire();
    connexion.organisationsConnues = [{ code: "cisss", nom: "CISSS de l'Outaouais", cible: CIBLE }];
    const identite = new FournisseurIdentiteMemoire();
    identite.estAdresseRefusee = true;
    const { container } = rendreRoute("/connexion?organisation=cisss", { session: sessionOnglet(""), connexion, fournisseurIdentite: identite });
    const bouton = await screen.findByRole("button", { name: "Se connecter avec le compte de l'organisation" }, ATTENTE);

    // Act
    await utilisateur.click(bouton);

    // Assert
    expect(await screen.findByRole("alert")).toHaveTextContent("Le fournisseur d'identité de votre organisation ne répond pas.");
    expect(bouton).toBeEnabled();
    expect(await violations(container)).toEqual([]);
  });

  it("explique une panne de l'API à la lecture de l'organisation", async () => {
    // Act
    rendreRoute("/connexion?organisation=panne", { session: sessionOnglet(""), connexion: new ConnexionMemoire(),
      fournisseurIdentite: new FournisseurIdentiteMemoire() });

    // Assert
    expect(await screen.findByRole("alert", undefined, ATTENTE)).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "Se connecter avec le compte de l'organisation" })).not.toBeInTheDocument();
  });
});

describe("Page de connexion soignée (ST-66)", () => {
  const PROFILS = [{ code: "administratrice-demo", libelles: { "fr-CA": "Administratrice de démonstration" }, portee: "locataire" as const },
    { code: "approbatrice-demo", libelles: { "fr-CA": "Approbatrice de démonstration" }, portee: "locataire" as const }];

  function avecProfils(): ConnexionMemoire {
    const connexion = new ConnexionMemoire();
    connexion.profilsProposes = [...PROFILS];
    return connexion;
  }

  it("présente la plateforme, ses quatre atouts et son éditeur, sans titre qui concurrence « Connexion » (CA-1)", async () => {
    // Act
    const { container } = rendreRoute("/connexion", { session: sessionOnglet(""), connexion: avecProfils(),
      fournisseurIdentite: new FournisseurIdentiteMemoire() });

    // Assert
    await screen.findByRole("button", { name: "Administratrice de démonstration" }, ATTENTE);
    expect(within(screen.getByRole("banner")).getByText("Plateforme PCI")).toBeInTheDocument();
    expect(within(screen.getByRole("list", { name: "Ce que la plateforme vous apporte" })).getAllByRole("listitem")).toHaveLength(4);
    expect(within(screen.getByRole("contentinfo")).getByText("Une solution de Vina IT Solution inc.")).toBeInTheDocument();
    expect(screen.getAllByRole("heading", { level: 1 }).map((titre) => titre.textContent)).toEqual(["Connexion"]);
    expect(container.querySelectorAll("svg:not([aria-hidden='true'])")).toHaveLength(0);
    expect(await violations(container)).toEqual([]);
  });

  it("annonce la déconnexion précédente dans un avis (CA-2)", async () => {
    // Act
    const { container } = rendreRoute("/connexion?motif=deconnexion", { session: sessionOnglet(""), connexion: avecProfils(),
      fournisseurIdentite: new FournisseurIdentiteMemoire() });

    // Assert
    expect(await screen.findByText("Vous êtes déconnecté.", undefined, ATTENTE)).toBeInTheDocument();
    expect(screen.getByText("Vous êtes déconnecté.").closest("[role='status']")).toHaveClass("avis");
    expect(await violations(container)).toEqual([]);
  });

  it.each(["inconnu", "toString", "__proto__", "constructor", "hasOwnProperty"])(
    "n'affiche aucun avis pour le motif inconnu « %s » (CA-2)", async (motif) => {
    // Act
    rendreRoute(`/connexion?motif=${motif}`, { session: sessionOnglet(""), connexion: avecProfils(),
      fournisseurIdentite: new FournisseurIdentiteMemoire() });

    // Assert
    await screen.findByRole("button", { name: "Administratrice de démonstration" }, ATTENTE);
    expect(document.querySelector(".avis")).toBeNull();
  });

  it("présente les profils en grille de cartes nommées par leur libellé (CA-3)", async () => {
    // Act
    const { container } = rendreRoute("/connexion", { session: sessionOnglet(""), connexion: avecProfils(),
      fournisseurIdentite: new FournisseurIdentiteMemoire() });

    // Assert
    const grille = await screen.findByRole("region", { name: "Utilisateurs de démonstration" }, ATTENTE);
    expect(within(grille).getAllByRole("button").map((bouton) => bouton.textContent)).toEqual(["Administratrice de démonstration",
      "Approbatrice de démonstration"]);
    expect(await violations(container)).toEqual([]);
  });

  it("ouvre la session du profil choisi et ramène à la page demandée (CA-3)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/connexion?retour=%2Fpatients", { session: sessionOnglet(""), connexion: avecProfils(),
      fournisseurIdentite: new FournisseurIdentiteMemoire() });
    const grille = await screen.findByRole("region", { name: "Utilisateurs de démonstration" }, ATTENTE);

    // Act
    await utilisateur.click(within(grille).getByRole("button", { name: "Approbatrice de démonstration" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Recherche de patients" }, ATTENTE)).toBeInTheDocument();
  });
});
