package ca.vinaitsolution.pci.documentation;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Normes §4 : le client traduit le {@code code} d'un problème RFC 9457, jamais le titre du serveur ; chaque code d'erreur dont le
 * serveur porte un titre a donc sa traduction sous {@code commun.erreur}, en fr-CA comme en en-CA. Sont exclus les textes que le
 * serveur rend lui-même (colonnes et titres des exports, courriels, préfactures).
 */
class TraductionsClientTest {

    private static final Path RESSOURCES = Path.of("..", "frontend", "src", "commun", "i18n", "ressources");
    private static final List<String> RENDUS_PAR_LE_SERVEUR = List.of("analytique.export.", "notification.courriel.",
            "locataire.prefacture.export.");
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Test
    void doitTraduireEnFrancaisChaqueCodeDErreurDuServeur() throws IOException {
        // Arrange
        Set<String> codes = codesDErreurDuServeur();

        // Act
        Set<String> manquants = manquants(codes, "fr-CA.json");

        // Assert
        assertThat(codes).isNotEmpty();
        assertThat(manquants).isEmpty();
    }

    @Test
    void doitTraduireEnAnglaisChaqueCodeDErreurDuServeur() throws IOException {
        // Arrange
        Set<String> codes = codesDErreurDuServeur();

        // Act
        Set<String> manquants = manquants(codes, "en-CA.json");

        // Assert
        assertThat(manquants).isEmpty();
    }

    private static Set<String> codesDErreurDuServeur() throws IOException {
        Properties titres = new Properties();
        try (InputStream flux = TraductionsClientTest.class.getResourceAsStream("/messages.properties")) {
            titres.load(flux);
        }
        return titres.stringPropertyNames().stream()
                .filter(code -> RENDUS_PAR_LE_SERVEUR.stream().noneMatch(code::startsWith))
                .collect(Collectors.toCollection(TreeSet::new));
    }

    private static Set<String> manquants(Set<String> codes, String langue) {
        JsonNode erreurs = JSON.readTree(RESSOURCES.resolve(langue).toFile()).path("commun").path("erreur");
        return codes.stream().filter(code -> !erreurs.has(code)).collect(Collectors.toCollection(TreeSet::new));
    }
}
