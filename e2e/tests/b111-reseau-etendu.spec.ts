import { expect, test, type Page } from "../src/session";
import { verifierConformite } from "../src/conformite";
import { B111 } from "../src/donnees";

/**
 * B.11.1 (ST-56) : la solution reste fonctionnelle et performante sur un réseau étendu — latence de plus de 100 ms, débit de
 * 10 Mb/s, simulés par le protocole DevTools de Chromium. Un écran atteint par la navigation de l'application est prêt (titre
 * affiché, requêtes de l'API terminées) dans le budget de ENF-031 ; sur la pile conteneurisée (nginx et ressources de
 * production), le premier chargement est compressé et tient dans ses budgets de temps et de volume.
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
  cdp.on("Network.loadingFinished", (evenement) => { octets += evenement.encodedDataLength; });
  cdp.on("Network.responseReceived", (evenement) => {
    const estStatique = evenement.type === "Script" || evenement.type === "Stylesheet";
    const encodage = Object.entries(evenement.response.headers).find(([nom]) => nom.toLowerCase() === "content-encoding")?.[1];
    if (estStatique && encodage === undefined) nonCompresses.push(evenement.response.url);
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
    await expect.poll(enCours).toBe(0);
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
