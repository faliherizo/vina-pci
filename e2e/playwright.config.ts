import { defineConfig, devices } from "@playwright/test";

/**
 * Quatre largeurs de référence (normes §7). La pile démarre seule : PostgreSQL (docker compose), API en profil « local » sur
 * le port 8092 (réservé aux E2E, 8091 étant l'API de mesure), client Vite (5181) muni d'un jeton de développement.
 */
const LARGEURS = [390, 768, 1280, 1680];
const API = "http://localhost:8092";

export default defineConfig({
  testDir: "tests",
  fullyParallel: true,
  reporter: [["list"], ["html", { outputFolder: "rapport/html", open: "never" }]],
  use: { baseURL: "http://localhost:5181", trace: "retain-on-failure" },
  projects: LARGEURS.map((largeur) => ({
    name: `largeur-${String(largeur)}`,
    use: { ...devices["Desktop Chrome"], viewport: { width: largeur, height: 900 } },
  })),
  webServer: [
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
