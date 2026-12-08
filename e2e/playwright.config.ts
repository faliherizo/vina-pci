import { defineConfig, devices } from "@playwright/test";

/**
 * Quatre largeurs de référence (normes §7). Par défaut la pile démarre seule : PostgreSQL (docker compose), API en profil
 * « local » sur le port 8092 (réservé aux E2E, 8091 étant l'API de mesure), client Vite (5181) muni d'un jeton de développement.
 * Avec `PCI_E2E_API` et `PCI_E2E_CLIENT` (service « e2e » de docker-compose.yml), la pile conteneurisée est visée telle quelle.
 */
const LARGEURS = [390, 768, 1280, 1680];
/**
 * Téléphones Android émulés (navigateur mobile : fenêtre d'affichage, densité, écran tactile) : Galaxy S21 FE (6,4 po, 412 px CSS)
 * et Galaxy S21 (6,2 po, 360 px CSS, plus étroit que la largeur de référence de 390 px). Limités aux écrans et à la connexion :
 * chaque écran inscrit dans donnees/ecrans.json y est contrôlé sans multiplier la suite complète.
 */
const TELEPHONES = [
  { nom: "mobile-s21-fe", ecran: { width: 412, height: 915 }, densite: 2.625 },
  { nom: "mobile-s21", ecran: { width: 360, height: 800 }, densite: 3 },
];
const ANDROID = "Mozilla/5.0 (Linux; Android 14; SM-G990B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36";
const ECRANS_MOBILES = /(ecrans|mt02ter-connexion)\.spec\.ts$/;
const API = "http://localhost:8092";
const CLIENT = process.env["PCI_E2E_CLIENT"] ?? "http://localhost:5181";
const PILE_FOURNIE = process.env["PCI_E2E_API"] !== undefined && process.env["PCI_E2E_CLIENT"] !== undefined;

export default defineConfig({
  testDir: "tests",
  fullyParallel: true,
  reporter: [["list"], ["html", { outputFolder: "rapport/html", open: "never" }]],
  use: { baseURL: CLIENT, trace: "retain-on-failure" },
  projects: [
    ...LARGEURS.map((largeur) => ({
      name: `largeur-${String(largeur)}`,
      use: { ...devices["Desktop Chrome"], viewport: { width: largeur, height: 900 } },
    })),
    ...TELEPHONES.map((telephone) => ({
      name: telephone.nom,
      testMatch: ECRANS_MOBILES,
      use: { ...devices["Desktop Chrome"], viewport: telephone.ecran, deviceScaleFactor: telephone.densite, isMobile: true,
        hasTouch: true, userAgent: ANDROID, locale: "fr-CA" },
    })),
  ],
  webServer: PILE_FOURNIE ? [] : [
    {
      command: "docker compose -f ../docker-compose.yml up -d --wait postgres && cd ../backend && ./mvnw -q spring-boot:run "
        + "-Dspring-boot.run.profiles=local -Dspring-boot.run.arguments=--server.port=8092",
      url: `${API}/actuator/health`,
      timeout: 240_000,
      reuseExistingServer: true,
    },
    {
      // Variables passées dans la commande : l'option « env » remplacerait tout l'environnement (PATH compris).
      command: `cd ../frontend && API_PROXY_TARGET=${API} VITE_JETON_DEVELOPPEMENT=$(../backend/outils/jeton-dev.sh) npm run dev`,
      url: "http://localhost:5181",
      timeout: 120_000,
      reuseExistingServer: true,
    },
  ],
});
