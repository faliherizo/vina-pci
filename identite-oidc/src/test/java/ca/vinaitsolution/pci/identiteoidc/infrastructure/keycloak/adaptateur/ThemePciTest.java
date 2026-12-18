package ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/** Cohérence du thème de connexion « pci » livré dans le JAR (gabarit, messages, script) avec l'authentificateur. */
class ThemePciTest {

    private static final String RACINE = "theme/pci/login/";

    private static String lire(String chemin) throws IOException {
        try (InputStream flux = ThemePciTest.class.getClassLoader().getResourceAsStream(chemin)) {
            assertThat(flux).as(chemin).isNotNull();
            return new String(flux.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static Properties proprietes(String chemin) throws IOException {
        Properties proprietes = new Properties();
        try (InputStream flux = ThemePciTest.class.getClassLoader().getResourceAsStream(chemin)) {
            proprietes.load(new InputStreamReader(flux, StandardCharsets.UTF_8));
        }
        return proprietes;
    }

    @Test
    void doitDeclarerLeThemeEtHeriterDuThemeParDefautDeKeycloak() throws IOException {
        // Arrange
        // Act
        String declaration = lire("META-INF/keycloak-themes.json");
        Properties theme = proprietes(RACINE + "theme.properties");

        // Assert
        assertThat(declaration).contains("\"pci\"").contains("\"login\"");
        assertThat(theme.getProperty("parent")).isEqualTo("keycloak.v2");
        assertThat(theme.getProperty("scripts")).isEqualTo("js/defi-anti-robot.js");
        assertThat(theme.getProperty("styles")).isEqualTo("css/styles.css css/vina.css");
        assertThat(lire(RACINE + "resources/js/defi-anti-robot.js")).contains("pci-defi-reponse").contains("pci-defi-etat");
    }

    @Test
    void doitPorterLeChampDeLaReponseLaZoneDEtatEtLAvertissementSansJavaScript() throws IOException {
        // Arrange
        // Act
        String gabarit = lire(RACINE + "login.ftl");

        // Assert
        assertThat(gabarit)
            .contains("<#if defiAntiRobot??>")
            .contains("name=\"" + FormulaireConnexionAntiRobot.CHAMP_REPONSE + "\"")
            .contains("id=\"pci-defi-reponse\"")
            .contains("data-sel=\"${defiAntiRobot.sel}\"")
            .contains("data-empreinte=\"${defiAntiRobot.empreinte}\"")
            .contains("data-borne=\"${defiAntiRobot.borne}\"")
            .contains("data-algorithme=\"${defiAntiRobot.algorithme}\"")
            .contains("role=\"status\"")
            .contains("<noscript>")
            .contains("msg(\"defiAntiRobotSansJavascript\")");
    }

    @Test
    void doitLierChaqueLibelleDeLEnrolementDuSecondFacteurASonChamp() throws IOException {
        // Arrange
        String gabarit = lire(RACINE + "login-config-totp.ftl");

        // Act
        String sansCommentaire = gabarit.substring(gabarit.indexOf("-->") + 3);

        // Assert
        assertThat(sansCommentaire)
            .contains("for=\"totp\"").contains("id=\"totp\"")
            .contains("for=\"userLabel\"").contains("id=\"userLabel\"")
            .doesNotContain("form-vertical-name");
    }

    @Test
    void doitTraduireChaqueMessageEnFrancaisEtEnAnglais() throws IOException {
        // Arrange
        Set<String> attendues = Set.of(MessagesDefi.MANQUANT, MessagesDefi.ECHU, MessagesDefi.REFUSE, "defiAntiRobotEnCours",
            "defiAntiRobotTermine", "defiAntiRobotImpossible", "defiAntiRobotSansJavascript");

        // Act
        Properties francais = proprietes(RACINE + "messages/messages_fr.properties");
        Properties anglais = proprietes(RACINE + "messages/messages_en.properties");

        // Assert
        assertThat(francais.stringPropertyNames()).isEqualTo(anglais.stringPropertyNames()).containsAll(attendues);
        assertThat(francais.getProperty("defiAntiRobotEnCours")).isEqualTo("Vérification anti-robot en cours…");
        assertThat(anglais.getProperty("defiAntiRobotEnCours")).isEqualTo("Anti-bot check in progress…");
    }

    @Test
    void doitHabillerLaPageAuxCouleursDeVinaAvecDesReperesAccessibles() throws IOException {
        // Arrange
        // Act
        String gabarit = lire(RACINE + "template.ftl");

        // Assert
        assertThat(gabarit)
            .contains("<html class=\"${properties.kcHtmlClass!} vina\"")
            .contains("<a class=\"vina-evitement\" href=\"#kc-page-title\">")
            .contains("<header id=\"kc-header\" class=\"vina-bandeau\">")
            .contains("<aside class=\"vina-presentation\" aria-label=")
            .contains("<footer class=\"vina-pied\">")
            .contains("aria-hidden=\"true\" focusable=\"false\"")
            .contains("<#nested \"form\">");
        assertThat(lire(RACINE + "resources/css/vina.css")).contains(".vina-contenu").contains("html.vina.pf-v5-theme-dark");
    }

    @Test
    void doitSuivreDAbordLeThemeChoisiDansLaPlateformePuisCeluiDeLAppareil() throws IOException {
        // Arrange
        // Act
        String gabarit = lire(RACINE + "template.ftl");

        // Assert
        assertThat(gabarit)
            .contains("localStorage.getItem(\"pci.apparence.theme\")")
            .contains("preference === \"sombre\" || (preference !== \"clair\" && mediaQuery.matches)");
    }

    @Test
    void doitTraduireChaqueMessageDuGabaritVina() throws IOException {
        // Arrange
        Matcher appels = Pattern.compile("msg\\(\"(vina\\w+)\"\\)").matcher(lire(RACINE + "template.ftl"));
        Properties francais = proprietes(RACINE + "messages/messages_fr.properties");
        Properties anglais = proprietes(RACINE + "messages/messages_en.properties");

        // Act
        Set<String> cles = appels.results().map(resultat -> resultat.group(1)).collect(Collectors.toSet());

        // Assert
        assertThat(cles).hasSize(9);
        assertThat(francais.stringPropertyNames()).containsAll(cles);
        assertThat(anglais.stringPropertyNames()).containsAll(cles);
    }
}
