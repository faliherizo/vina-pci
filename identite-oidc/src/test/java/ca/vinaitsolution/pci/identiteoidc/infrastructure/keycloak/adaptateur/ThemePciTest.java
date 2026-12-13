package ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.Set;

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
}
