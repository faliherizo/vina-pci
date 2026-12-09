import { describe, expect, it } from "vitest";
import { base64Url, CLE_CIBLE, CLE_DEMANDE, CLE_IDENTITE, nonceDuJeton, CLE_INACTIVITE, CLE_RENOUVELLEMENT, FournisseurIdentiteHttp } from "./FournisseurIdentiteHttp";

const ORIGINE = "http://localhost:5182";
const ROYAUME = `${ORIGINE}/oidc/realms/pci-demo`;
const CONFIGURATION = { authorization_endpoint: `${ROYAUME}/protocol/openid-connect/auth`,
  token_endpoint: `${ROYAUME}/protocol/openid-connect/token`, end_session_endpoint: `${ROYAUME}/protocol/openid-connect/logout` };

const ENTRA = { emetteur: "https://login.exemple.test/a/v2.0/", client: "client-a", etendue: "api://a/acces_application" };

function configuration(url: string) {
  return url.startsWith(ENTRA.emetteur) ? { authorization_endpoint: "https://login.exemple.test/a/authorize",
    token_endpoint: "https://login.exemple.test/a/token" } : CONFIGURATION;
}

function idToken(nonce: string): string {
  return `e.${btoa(JSON.stringify({ nonce })).replace(/=+$/, "")}.s`;
}

class StockageMemoire {
  readonly valeurs = new Map<string, string>();
  getItem(cle: string): string | null { return this.valeurs.get(cle) ?? null; }
  setItem(cle: string, valeur: string): void { this.valeurs.set(cle, valeur); }
  removeItem(cle: string): void { this.valeurs.delete(cle); }
}

function fournisseur(reponseJeton: { readonly status: number; readonly corps: unknown } = { status: 200,
  corps: { access_token: "jeton-acces", refresh_token: "jeton-renouvellement", refresh_expires_in: 1800 } }) {
  const stockage = new StockageMemoire();
  const appels: { url: string; corps: string }[] = [];
  const transport = (url: string, options?: RequestInit) => {
    appels.push({ url, corps: options?.body instanceof URLSearchParams ? options.body.toString() : "" });
    const corps = url.endsWith("openid-configuration") ? configuration(url) : reponseJeton.corps;
    const status = url.endsWith("openid-configuration") ? 200 : reponseJeton.status;
    return Promise.resolve(new Response(JSON.stringify(corps), { status }));
  };
  const crypto = { aleatoire: (octets: number) => new Uint8Array(octets).fill(7), sha256: () => Promise.resolve(new Uint8Array([1, 2, 3])) };
  const soumissions: { adresse: string; champs: Readonly<Record<string, string>> }[] = [];
  const soumettre = (adresse: string, champs: Readonly<Record<string, string>>) => { soumissions.push({ adresse, champs }); };
  return { stockage, appels, soumissions,
    oidc: new FournisseurIdentiteHttp(ORIGINE, "pci-demo", "pci-web", { stockage, crypto, transport, soumettre }) };
}

describe("FournisseurIdentiteHttp", () => {
  it("compose l'adresse de connexion avec PKCE S256 et mémorise la demande", async () => {
    // Arrange
    const { oidc, stockage } = fournisseur();

    // Act
    const adresse = new URL(await oidc.adresseConnexion("/patients"));

    // Assert
    expect(adresse.origin + adresse.pathname).toBe(CONFIGURATION.authorization_endpoint);
    expect(adresse.searchParams.get("code_challenge")).toBe(base64Url(new Uint8Array([1, 2, 3])));
    expect(adresse.searchParams.get("code_challenge_method")).toBe("S256");
    expect(adresse.searchParams.get("redirect_uri")).toBe(`${ORIGINE}/connexion/organisation`);
    expect(JSON.parse(stockage.getItem(CLE_DEMANDE) ?? "{}")).toMatchObject({ retour: "/patients" });
  });

  it("échange le code contre un jeton, mémorise le renouvellement et l'inactivité", async () => {
    // Arrange
    const { oidc, stockage, appels } = fournisseur();
    const etat = new URL(await oidc.adresseConnexion("/alertes")).searchParams.get("state") ?? "";

    // Act
    const session = await oidc.echanger("code-1", etat);

    // Assert
    expect(session).toEqual({ jeton: "jeton-acces", retour: "/alertes" });
    expect(appels.at(-1)?.corps).toContain("grant_type=authorization_code");
    expect(appels.at(-1)?.corps).toContain("code_verifier=");
    expect(stockage.getItem(CLE_RENOUVELLEMENT)).toBe("jeton-renouvellement");
    expect(oidc.inactivite()).toBe(1_800_000);
    expect(stockage.getItem(CLE_DEMANDE)).toBeNull();
  });

  it("refuse un état qui ne correspond pas à la demande", async () => {
    // Arrange
    const { oidc } = fournisseur();
    await oidc.adresseConnexion("/");

    // Act
    const echange = oidc.echanger("code-1", "autre-etat");

    // Assert
    await expect(echange).rejects.toThrow("État de connexion invalide");
  });

  it("renouvelle le jeton par le jeton de renouvellement mémorisé", async () => {
    // Arrange
    const { oidc, stockage, appels } = fournisseur();
    stockage.setItem(CLE_RENOUVELLEMENT, "ancien");

    // Act
    const jeton = await oidc.renouveler();

    // Assert
    expect(jeton).toBe("jeton-acces");
    expect(appels.at(-1)?.corps).toContain("refresh_token=ancien");
  });

  it("ne renouvelle rien sans jeton de renouvellement", async () => {
    // Act
    const jeton = await fournisseur().oidc.renouveler();

    // Assert
    expect(jeton).toBeNull();
  });

  it("oublie la session quand le renouvellement est refusé", async () => {
    // Arrange
    const { oidc, stockage } = fournisseur({ status: 400, corps: { error: "invalid_grant" } });
    stockage.setItem(CLE_RENOUVELLEMENT, "echu");
    stockage.setItem(CLE_INACTIVITE, "1800000");

    // Act
    const jeton = await oidc.renouveler();

    // Assert
    expect(jeton).toBeNull();
    expect(oidc.inactivite()).toBeNull();
  });

  it("se dit indisponible quand la configuration publique ne répond pas", async () => {
    // Arrange
    const transport = () => Promise.resolve(new Response("", { status: 502 }));
    const oidc = new FournisseurIdentiteHttp(ORIGINE, "pci-demo", "pci-web", { stockage: new StockageMemoire(),
      crypto: { aleatoire: (octets: number) => new Uint8Array(octets), sha256: () => Promise.resolve(new Uint8Array()) }, transport,
      soumettre: () => undefined });

    // Act
    const disponible = await oidc.estDisponible();

    // Assert
    expect(disponible).toBe(false);
  });

  it.each([
    ["sous-domaine d'une organisation", "https://demo.pci.exemple.ca", "pci.exemple.ca", "demo"],
    ["domaine principal", "https://pci.exemple.ca", "pci.exemple.ca", null],
    ["domaine des organisations non configuré", "https://demo.pci.exemple.ca", "", null],
  ] as const)("organisation de l'adresse : %s", (_cas, origine, domaineOrganisations, attendue) => {
    // Arrange
    const oidc = new FournisseurIdentiteHttp(origine, "pci-plateforme", "pci-web", { stockage: new StockageMemoire(),
      crypto: { aleatoire: (octets: number) => new Uint8Array(octets), sha256: () => Promise.resolve(new Uint8Array()) },
      soumettre: () => undefined, transport: () => Promise.reject(new Error("aucun appel attendu")), domaineOrganisations });

    // Act
    const organisation = oidc.organisationDeLAdresse();

    // Assert
    expect(organisation).toBe(attendue);
  });

  it.each([
    ["console de l'éditeur", true, true],
    ["non précisé", undefined, false],
  ] as const)("fournisseur par défaut : %s", (_cas, estConsoleParDefaut, attendu) => {
    // Arrange
    const oidc = new FournisseurIdentiteHttp("https://pci.exemple.ca", "pci-plateforme", "pci-web", { stockage: new StockageMemoire(),
      crypto: { aleatoire: (octets: number) => new Uint8Array(octets), sha256: () => Promise.resolve(new Uint8Array()) },
      soumettre: () => undefined, transport: () => Promise.reject(new Error("aucun appel attendu")), ...(estConsoleParDefaut === undefined ? {} : { estConsoleParDefaut }) });

    // Act
    const estConsole = oidc.estConsoleParDefaut();

    // Assert
    expect(estConsole).toBe(attendu);
  });

  it("se dit disponible quand la configuration publique répond", async () => {
    // Act
    const disponible = await fournisseur().oidc.estDisponible();

    // Assert
    expect(disponible).toBe(true);
  });

  it("garde un délai d'inactivité par défaut si le fournisseur ne le donne pas", async () => {
    // Arrange
    const { oidc, stockage } = fournisseur({ status: 200, corps: { access_token: "a" } });
    stockage.setItem(CLE_RENOUVELLEMENT, "r");

    // Act
    await oidc.renouveler();

    // Assert
    expect(oidc.inactivite()).toBe(1_800_000);
  });

  it("refuse un échange sans demande mémorisée", async () => {
    // Act
    const echange = fournisseur().oidc.echanger("code-1", "etat");

    // Assert
    await expect(echange).rejects.toThrow("État de connexion invalide");
  });

  it("revient à l'accueil si la demande ne porte pas de page de retour", async () => {
    // Arrange
    const { oidc, stockage } = fournisseur();
    stockage.setItem(CLE_DEMANDE, JSON.stringify({ verificateur: "v", etat: "e" }));

    // Act
    const session = await oidc.echanger("code-1", "e");

    // Assert
    expect(session.retour).toBe("/");
  });


  it("demande l'étendue de l'API et un nonce au fournisseur de l'organisation (MT-12 a)", async () => {
    // Arrange
    const { oidc, appels, stockage } = fournisseur();

    // Act
    const adresse = new URL(await oidc.adresseConnexion("/", ENTRA));

    // Assert
    expect(appels[0]?.url).toBe("https://login.exemple.test/a/v2.0/.well-known/openid-configuration");
    expect(adresse.origin + adresse.pathname).toBe("https://login.exemple.test/a/authorize");
    expect(adresse.searchParams.get("scope")).toBe("openid api://a/acces_application");
    expect(adresse.searchParams.get("client_id")).toBe("client-a");
    expect(adresse.searchParams.get("nonce")).toBe((JSON.parse(stockage.getItem(CLE_DEMANDE) ?? "{}") as { nonce?: string }).nonce);
    expect(JSON.parse(stockage.getItem(CLE_CIBLE) ?? "{}")).toEqual(ENTRA);
  });

  it("échange et renouvelle auprès du fournisseur de la connexion en cours", async () => {
    // Arrange
    const { oidc, appels } = fournisseur();
    const etat = new URL(await oidc.adresseConnexion("/", ENTRA)).searchParams.get("state") ?? "";
    await oidc.echanger("code-1", etat);

    // Act
    await oidc.renouveler();

    // Assert
    expect(appels.at(-1)?.url).toBe("https://login.exemple.test/a/token");
    expect(appels.at(-1)?.corps).toContain("client_id=client-a");
  });

  it("refuse un id_token dont le nonce n'est pas celui de la demande", async () => {
    // Arrange
    const { oidc } = fournisseur({ status: 200, corps: { access_token: "jeton", id_token: idToken("autre") } });
    const etat = new URL(await oidc.adresseConnexion("/", ENTRA)).searchParams.get("state") ?? "";

    // Act
    const echange = oidc.echanger("code-1", etat);

    // Assert
    await expect(echange).rejects.toThrow("Nonce de connexion invalide");
  });

  it("accepte un id_token portant le nonce de la demande", async () => {
    // Arrange
    const { oidc, stockage } = fournisseur({ status: 200, corps: { access_token: "jeton", id_token: idToken(base64Url(new Uint8Array(24).fill(7))) } });
    const etat = new URL(await oidc.adresseConnexion("/", ENTRA)).searchParams.get("state") ?? "";

    // Act
    const session = await oidc.echanger("code-1", etat);

    // Assert
    expect(session.jeton).toBe("jeton");
    expect(stockage.getItem(CLE_DEMANDE)).toBeNull();
  });

  it("ferme la session du fournisseur par un POST portant l'id_token, puis revient à la page demandée", async () => {
    // Arrange
    const jetonIdentite = idToken(base64Url(new Uint8Array(24).fill(7)));
    const { oidc, stockage, soumissions } = fournisseur({ status: 200, corps: { access_token: "jeton", id_token: jetonIdentite,
      refresh_token: "r" } });
    const etat = new URL(await oidc.adresseConnexion("/")).searchParams.get("state") ?? "";
    await oidc.echanger("code-1", etat);

    // Act
    await oidc.deconnecter("/connexion?retour=%2F&motif=deconnexion");

    // Assert
    expect(soumissions).toEqual([{ adresse: `${ROYAUME}/protocol/openid-connect/logout`, champs: { client_id: "pci-web",
      id_token_hint: jetonIdentite, post_logout_redirect_uri: `${ORIGINE}/connexion?retour=%2F&motif=deconnexion` } }]);
    expect([CLE_IDENTITE, CLE_RENOUVELLEMENT, CLE_INACTIVITE, CLE_CIBLE].map((cle) => stockage.getItem(cle))).toEqual([null, null, null, null]);
  });

  it("n'envoie rien au fournisseur pour une session qu'il n'a pas ouverte", async () => {
    // Arrange
    const { oidc, soumissions, appels } = fournisseur();

    // Act
    await oidc.deconnecter("/connexion");

    // Assert
    expect(soumissions).toEqual([]);
    expect(appels).toEqual([]);
  });

  it("se contente d'oublier la session si le fournisseur n'annonce pas de fin de session", async () => {
    // Arrange
    const { oidc, stockage, soumissions } = fournisseur();
    stockage.setItem(CLE_CIBLE, JSON.stringify(ENTRA));
    stockage.setItem(CLE_IDENTITE, "e.c.s");

    // Act
    await oidc.deconnecter("/connexion");

    // Assert
    expect(soumissions).toEqual([]);
    expect(stockage.getItem(CLE_IDENTITE)).toBeNull();
  });

  it("se contente d'oublier la session si le fournisseur ne répond pas", async () => {
    // Arrange
    const stockage = new StockageMemoire();
    stockage.setItem(CLE_IDENTITE, "e.c.s");
    const soumissions: string[] = [];
    const oidc = new FournisseurIdentiteHttp(ORIGINE, "pci-demo", "pci-web", { stockage,
      crypto: { aleatoire: (octets: number) => new Uint8Array(octets), sha256: () => Promise.resolve(new Uint8Array()) },
      transport: () => Promise.resolve(new Response("", { status: 502 })), soumettre: (adresse) => { soumissions.push(adresse); } });

    // Act
    await oidc.deconnecter("/connexion");

    // Assert
    expect(soumissions).toEqual([]);
    expect(stockage.getItem(CLE_IDENTITE)).toBeNull();
  });

  it("ne lit aucun nonce sans id_token", () => {
    // Act
    const nonce = nonceDuJeton(undefined);

    // Assert
    expect(nonce).toBeUndefined();
  });
});
