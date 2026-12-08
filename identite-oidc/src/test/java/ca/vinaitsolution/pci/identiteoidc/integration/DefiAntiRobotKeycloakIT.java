package ca.vinaitsolution.pci.identiteoidc.integration;

import ca.vinaitsolution.pci.identiteoidc.domaine.service.FonctionEmpreinte;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.MountableFile;

import java.io.IOException;
import java.net.CookieHandler;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ST-55 sur un Keycloak 26.8.2 réel (Testcontainers) avec le JAR du module : flux « pci-navigateur », thème « pci », défi refusé ou
 * accepté, et compteur de la détection des attaques par force brute inchangé par un refus du défi.
 * Lancement : {@code cd identite-oidc && ./mvnw -Pintegration verify} (Docker requis ; hors de « verify » par défaut).
 */
@Testcontainers
class DefiAntiRobotKeycloakIT {

    private static final String ROYAUME = "pci-integration";
    private static final String COMPTE = "alice-integration";
    private static final String MOT_DE_PASSE = "Mot-De-Passe-Fictif-55";
    private static final String ADMINISTRATEUR = "admin";
    private static final String MOT_DE_PASSE_ADMINISTRATEUR = "admin-integration-fictif";
    private static final String RAPPEL = "http://localhost/rappel";

    @Container
    private static final GenericContainer<?> KEYCLOAK = new GenericContainer<>("quay.io/keycloak/keycloak:26.8.2")
        .withCopyFileToContainer(MountableFile.forHostPath(Path.of("target", "pci-identite-oidc.jar")),
            "/opt/keycloak/providers/pci-identite-oidc.jar")
        .withCopyFileToContainer(MountableFile.forClasspathResource("royaume-integration.json"),
            "/opt/keycloak/data/import/royaume-integration.json")
        .withEnv("KC_BOOTSTRAP_ADMIN_USERNAME", ADMINISTRATEUR)
        .withEnv("KC_BOOTSTRAP_ADMIN_PASSWORD", MOT_DE_PASSE_ADMINISTRATEUR)
        .withCommand("start-dev", "--import-realm")
        .withExposedPorts(8080)
        .waitingFor(Wait.forHttp("/realms/" + ROYAUME).forStatusCode(200).withStartupTimeout(Duration.ofMinutes(5)));

    private static final Pattern ACTION = Pattern.compile("<form id=\"kc-form-login\"[^>]*?action=\"([^\"]+)\"");
    private static final Pattern SEL = Pattern.compile("data-sel=\"([0-9a-f]+)\"");
    private static final Pattern EMPREINTE = Pattern.compile("data-empreinte=\"([0-9a-f]+)\"");
    private static final Pattern BORNE = Pattern.compile("data-borne=\"(\\d+)\"");

    /** Page de connexion ouverte dans un navigateur simulé (cookies conservés, redirections non suivies). */
    private record Page(HttpClient client, String html) {
    }

    /**
     * Cookies d'un navigateur sur {@code localhost} : Keycloak 26 pose ses cookies de session avec l'attribut {@code Secure} même en
     * HTTP ; un navigateur les renvoie (localhost est un contexte sûr), le {@code CookieManager} du JDK les écarte, d'où un 400.
     */
    private static final class CookiesDeNavigateur extends CookieHandler {

        private final Map<String, String> valeurs = new ConcurrentHashMap<>();

        @Override
        public Map<String, List<String>> get(URI adresse, Map<String, List<String>> entetes) {
            if (valeurs.isEmpty()) {
                return Map.of();
            }
            String cookies = valeurs.entrySet().stream().map(cookie -> cookie.getKey() + "=" + cookie.getValue())
                .collect(Collectors.joining("; "));
            return Map.of("Cookie", List.of(cookies));
        }

        @Override
        public void put(URI adresse, Map<String, List<String>> entetes) {
            entetes.forEach((nom, valeursEntete) -> {
                if ("Set-Cookie".equalsIgnoreCase(nom)) {
                    valeursEntete.forEach(this::retenir);
                }
            });
        }

        private void retenir(String entete) {
            String paire = entete.split(";", 2)[0];
            int egal = paire.indexOf('=');
            String nom = paire.substring(0, egal).trim();
            if (entete.contains("Max-Age=0")) {
                valeurs.remove(nom);
            } else {
                valeurs.put(nom, paire.substring(egal + 1));
            }
        }
    }

    private static String base() {
        return "http://" + KEYCLOAK.getHost() + ":" + KEYCLOAK.getMappedPort(8080);
    }

    private static String extraire(Pattern motif, String html) {
        Matcher trouve = motif.matcher(html);
        assertThat(trouve.find()).as("motif %s absent de la page", motif).isTrue();
        return trouve.group(1).replace("&amp;", "&");
    }

    private static String formulaire(Map<String, String> champs) {
        return champs.entrySet().stream()
            .map(champ -> URLEncoder.encode(champ.getKey(), StandardCharsets.UTF_8) + "=" + URLEncoder.encode(champ.getValue(), StandardCharsets.UTF_8))
            .collect(Collectors.joining("&"));
    }

    private static Page ouvrirLaPageDeConnexion() throws IOException, InterruptedException {
        HttpClient client = HttpClient.newBuilder().cookieHandler(new CookiesDeNavigateur()).followRedirects(HttpClient.Redirect.NEVER).build();
        String adresse = base() + "/realms/" + ROYAUME + "/protocol/openid-connect/auth?client_id=pci-web&response_type=code&scope=openid"
            + "&redirect_uri=" + URLEncoder.encode(RAPPEL, StandardCharsets.UTF_8);
        HttpResponse<String> reponse = client.send(HttpRequest.newBuilder(URI.create(adresse)).GET().build(), HttpResponse.BodyHandlers.ofString());
        assertThat(reponse.statusCode()).isEqualTo(200);
        return new Page(client, reponse.body());
    }

    /** Résout le défi publié par la page, comme le script du thème. */
    private static String solution(String html) {
        String sel = extraire(SEL, html);
        String empreinte = extraire(EMPREINTE, html);
        int borne = Integer.parseInt(extraire(BORNE, html));
        FonctionEmpreinte sha256 = FonctionEmpreinte.sha256();
        for (int nombre = 0; nombre <= borne; nombre++) {
            if (sha256.calculer(sel + nombre).equals(empreinte)) {
                return Integer.toString(nombre);
            }
        }
        throw new AssertionError("défi sans solution dans sa borne");
    }

    private static HttpResponse<String> soumettre(Page page, String motDePasse, String reponse) throws IOException, InterruptedException {
        Map<String, String> champs = new LinkedHashMap<>();
        champs.put("username", COMPTE);
        champs.put("password", motDePasse);
        if (reponse != null) {
            champs.put("defiAntiRobot", reponse);
        }
        HttpRequest requete = HttpRequest.newBuilder(URI.create(extraire(ACTION, page.html())))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(formulaire(champs))).build();
        return page.client().send(requete, HttpResponse.BodyHandlers.ofString());
    }

    private static String jetonAdministrateur() throws IOException, InterruptedException {
        String corps = formulaire(Map.of("grant_type", "password", "client_id", "admin-cli", "username", ADMINISTRATEUR,
            "password", MOT_DE_PASSE_ADMINISTRATEUR));
        HttpResponse<String> reponse = HttpClient.newHttpClient().send(
            HttpRequest.newBuilder(URI.create(base() + "/realms/master/protocol/openid-connect/token"))
                .header("Content-Type", "application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(corps)).build(),
            HttpResponse.BodyHandlers.ofString());
        return extraire(Pattern.compile("\"access_token\"\\s*:\\s*\"([^\"]+)\""), reponse.body());
    }

    private static String lireEnAdministrateur(String chemin) throws IOException, InterruptedException {
        HttpResponse<String> reponse = HttpClient.newHttpClient().send(
            HttpRequest.newBuilder(URI.create(base() + "/admin/realms/" + ROYAUME + chemin))
                .header("Authorization", "Bearer " + jetonAdministrateur()).GET().build(),
            HttpResponse.BodyHandlers.ofString());
        return reponse.body();
    }

    private static int echecsComptes() throws IOException, InterruptedException {
        String compte = lireEnAdministrateur("/users?exact=true&username=" + COMPTE);
        String identifiant = extraire(Pattern.compile("\"id\"\\s*:\\s*\"([^\"]+)\""), compte);
        String etat = lireEnAdministrateur("/attack-detection/brute-force/users/" + identifiant);
        return Integer.parseInt(extraire(Pattern.compile("\"numFailures\"\\s*:\\s*(\\d+)"), etat));
    }

    @Test
    void doitPublierUnDefiSurLaPageDeConnexionDuThemePci() throws Exception {
        // Arrange
        // Act
        Page page = ouvrirLaPageDeConnexion();

        // Assert
        assertThat(page.html()).contains("id=\"pci-defi-reponse\"").contains("role=\"status\"").contains("data-algorithme=\"SHA-256\"");
        assertThat(extraire(BORNE, page.html())).isEqualTo("1000");
    }

    @Test
    void doitRefuserUneSoumissionSansReponseMemeAvecLeBonMotDePasse() throws Exception {
        // Arrange
        Page page = ouvrirLaPageDeConnexion();

        // Act
        HttpResponse<String> reponse = soumettre(page, MOT_DE_PASSE, null);

        // Assert
        assertThat(reponse.statusCode()).isEqualTo(200);
        assertThat(reponse.body()).contains("La vérification anti-robot n’a pas été faite").contains("id=\"pci-defi-reponse\"");
    }

    @Test
    void doitRefuserUneReponseFausse() throws Exception {
        // Arrange
        Page page = ouvrirLaPageDeConnexion();

        // Act
        HttpResponse<String> reponse = soumettre(page, MOT_DE_PASSE, "1000001");

        // Assert
        assertThat(reponse.statusCode()).isEqualTo(200);
        assertThat(reponse.body()).contains("La vérification anti-robot a échoué");
    }

    @Test
    void doitNeJamaisCompterUnRefusDuDefiDansLeVerrouillageDuCompte() throws Exception {
        // Arrange
        Page page = ouvrirLaPageDeConnexion();
        HttpResponse<String> mauvaisMotDePasse = soumettre(page, "mot-de-passe-errone", solution(page.html()));
        Page apresEchec = new Page(page.client(), mauvaisMotDePasse.body());
        int echecsAvant = echecsComptes();

        // Act
        Page derniere = rejouerSansReponse(apresEchec, 5);

        // Assert
        assertThat(echecsAvant).isEqualTo(1);
        assertThat(echecsComptes()).isEqualTo(echecsAvant);
        assertThat(derniere.html()).contains("La vérification anti-robot n’a pas été faite");
    }

    /** Soumissions sans réponse au défi, après un premier essai qui a laissé la note ATTEMPTED_USERNAME dans la session. */
    private static Page rejouerSansReponse(Page page, int fois) throws IOException, InterruptedException {
        Page courante = page;
        for (int essai = 0; essai < fois; essai++) {
            courante = new Page(courante.client(), soumettre(courante, "mot-de-passe-errone", null).body());
        }
        return courante;
    }

    @Test
    void doitOuvrirLaSessionQuandLeDefiEstResoluEtLeMotDePasseJuste() throws Exception {
        // Arrange
        Page page = ouvrirLaPageDeConnexion();

        // Act
        HttpResponse<String> reponse = soumettre(page, MOT_DE_PASSE, solution(page.html()));

        // Assert
        assertThat(reponse.statusCode()).isEqualTo(302);
        assertThat(reponse.headers().firstValue("Location")).hasValueSatisfying(lieu -> assertThat(lieu).startsWith(RAPPEL).contains("code="));
    }
}
