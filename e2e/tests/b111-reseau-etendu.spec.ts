import { expect, test, type APIRequestContext, type Page } from "../src/session";
import { jeton } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { B111 } from "../src/donnees";

/**
 * B.11.1 (ST-56) : la solution reste fonctionnelle et performante sur un réseau étendu — latence de plus de 100 ms, débit de
 * 10 Mb/s, simulés par le protocole DevTools de Chromium. Un écran atteint par la navigation de l'application est prêt (titre
 * affiché, requêtes de l'API terminées) dans le budget de ENF-031 ; le premier chargement est compressé et tient dans ses budgets
 * de temps et de volume ; aucune réponse de l'API n'est compressée (BREACH). Toute la spécification ne s'exécute que sur la pile
 * conteneurisée (`docker compose --profile e2e run --rm e2e`) : nginx et ressources de production ; elle est ignorée contre Vite.
 */
const EST_PILE_CONTENEURISEE = process.env["PCI_E2E_API"] !== undefined && process.env["PCI_E2E_CLIENT"] !== undefined;

type SessionCdp = Awaited<ReturnType<ReturnType<Page["context"]>["newCDPSession"]>>;

/** Bride la page au lien étendu de B.11.1 (latence aller-retour, débit montant et descendant). */
async function reseauEtendu(page: Page): Promise<SessionCdp> {
  const cdp = await page.context().newCDPSession(page);
  await cdp.send("Network.enable");
  const octetsParSeconde = (B111.reseau.debitMbps * 1_000_000) / 8;
  await cdp.send("Network.emulateNetworkConditions", { offline: false, latency: B111.reseau.latenceMs,
    downloadThroughput: octetsParSeconde, uploadThroughput: octetsParSeconde });
  return cdp;
}

/** Nombre de requêtes de l'API encore en vol pour cette page. */
function requetesApiEnCours(page: Page): () => number {
  const enVol = new Set<unknown>();
  page.on("request", (requete) => { if (requete.url().includes("/api/")) enVol.add(requete); });
  page.on("requestfinished", (requete) => { enVol.delete(requete); });
  page.on("requestfailed", (requete) => { enVol.delete(requete); });
  return () => enVol.size;
}

/** Navigation de l'application (sans rechargement), comme un lien du menu : React Router suit l'historique. */
async function naviguer(page: Page, chemin: string): Promise<void> {
  await page.evaluate((cible) => {
    history.pushState(null, "", cible);
    dispatchEvent(new PopStateEvent("popstate"));
  }, chemin);
}

/** Octets reçus (compressés) et ressources statiques servies sans compression, depuis le début de la mesure. */
function mesurerTransfert(cdp: SessionCdp) {
  let octets = 0;
  const nonCompresses: string[] = [];
  const statiquesBruts = new Map<string, string>();
  cdp.on("Network.responseReceived", (evenement) => {
    const estStatique = evenement.type === "Script" || evenement.type === "Stylesheet";
    const encodage = Object.entries(evenement.response.headers).find(([nom]) => nom.toLowerCase() === "content-encoding")?.[1];
    if (estStatique && encodage === undefined) statiquesBruts.set(evenement.requestId, evenement.response.url);
  });
  // nginx ne compresse pas sous gzip_min_length (pci-compression.conf) : une ressource plus petite n'est pas un défaut.
  cdp.on("Network.loadingFinished", (evenement) => {
    octets += evenement.encodedDataLength;
    const adresse = statiquesBruts.get(evenement.requestId);
    if (adresse !== undefined && evenement.encodedDataLength >= B111.breach.seuilCompressionOctets) nonCompresses.push(adresse);
  });
  return { octets: () => octets, nonCompresses: () => nonCompresses };
}

/** Le serveur Vite sert des modules non regroupés (un aller-retour par module) : seule la pile de production est représentative. */
const POURQUOI_PILE = "Mesuré sur la pile conteneurisée : nginx et ressources de production (le serveur Vite ne les sert pas)";

for (const ecran of B111.ecrans) {
  test(`B.11.1 : « ${ecran.titre} » est prêt dans le budget sur un réseau étendu`, async ({ page }) => {
    test.skip(!EST_PILE_CONTENEURISEE, POURQUOI_PILE);

    // Arrange
    await page.goto(B111.depart.chemin);
    await expect(page.getByRole("heading", { level: 1, name: B111.depart.titre })).toBeVisible();
    const enCours = requetesApiEnCours(page);
    await reseauEtendu(page);
    const debut = Date.now();

    // Act
    await naviguer(page, ecran.chemin);

    // Assert
    await expect(page.getByRole("heading", { level: 1, name: ecran.titre })).toBeVisible();
    await expect.poll(enCours, { intervals: [50] }).toBe(0);
    expect(Date.now() - debut).toBeLessThanOrEqual(B111.budgets.ecranMs);
    await verifierConformite(page);
  });
}

test("B.11.1 : le premier chargement est compressé et tient dans ses budgets sur un réseau étendu", async ({ page }) => {
  test.skip(!EST_PILE_CONTENEURISEE, POURQUOI_PILE);

  // Arrange
  const transfert = mesurerTransfert(await reseauEtendu(page));
  const debut = Date.now();

  // Act
  await page.goto(B111.depart.chemin);

  // Assert
  await expect(page.getByRole("heading", { level: 1, name: B111.depart.titre })).toBeVisible();
  expect(Date.now() - debut).toBeLessThanOrEqual(B111.budgets.premierChargementMs);
  expect(transfert.octets()).toBeLessThanOrEqual(B111.budgets.premierChargementOctets);
  expect(transfert.nonCompresses()).toEqual([]);
});

/** Réponse demandée compressée, comme le ferait un navigateur. */
function lire(api: APIRequestContext, chemin: string) {
  return api.get(chemin, { headers: { "Accept-Encoding": "gzip, deflate, br", Authorization: `Bearer ${jeton(B111.breach.tenant)}` } });
}

/** Une réponse sous le seuil de gzip ne serait jamais compressée : elle ne prouverait rien, d'où la taille exigée. */
for (const chemin of B111.breach.sansCompression) {
  test(`B.11.1, CA-3 : ${chemin} n'est jamais compressé, même demandé (BREACH)`, async ({ request }) => {
    test.skip(!EST_PILE_CONTENEURISEE, POURQUOI_PILE);

    // Arrange
    const attendu = undefined;

    // Act
    const reponse = await lire(request, chemin);

    // Assert
    expect(reponse.ok()).toBe(true);
    expect((await reponse.body()).length).toBeGreaterThanOrEqual(B111.breach.seuilCompressionOctets);
    expect(reponse.headers()["content-encoding"]).toBe(attendu);
  });
}

test("B.11.1, CA-3 : un script de production est compressé et garde les en-têtes de sécurité", async ({ request }) => {
  test.skip(!EST_PILE_CONTENEURISEE, POURQUOI_PILE);

  // Arrange
  const page = await (await lire(request, B111.breach.statiques[0] ?? "/")).text();
  const script = /<script[^>]+src="([^"]+\.js)"/.exec(page)?.[1] ?? "";

  // Act
  const reponse = await lire(request, script);

  // Assert
  expect(reponse.headers()["content-encoding"]).toBe("gzip");
  expect(B111.breach.enTetesSecurite.filter((nom) => reponse.headers()[nom] === undefined)).toEqual([]);
});

test("B.11.1, CA-3 : la page de l'application garde les en-têtes de sécurité", async ({ request }) => {
  test.skip(!EST_PILE_CONTENEURISEE, POURQUOI_PILE);

  // Arrange
  const chemin = B111.breach.statiques[0] ?? "/";

  // Act
  const reponse = await lire(request, chemin);

  // Assert
  expect(B111.breach.enTetesSecurite.filter((nom) => reponse.headers()[nom] === undefined)).toEqual([]);
});
