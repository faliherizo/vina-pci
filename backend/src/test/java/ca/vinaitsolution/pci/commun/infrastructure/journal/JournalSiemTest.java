package ca.vinaitsolution.pci.commun.infrastructure.journal;

import ca.vinaitsolution.pci.support.JournalCapture;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.LoggerContext;
import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.boot.logging.logback.StructuredLogEncoder;
import org.springframework.core.env.Environment;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** ST-40 : un fait de sécurité devient une entrée du journal SIEM étiquetée SIEM, en champs ECS, sans autre contenu que ses champs. */
class JournalSiemTest {

    private final JournalSiem journal = new JournalSiem();

    @Test
    void doitEcrireUneEntreeEtiqueteeSiemEnChampsEcs() {
        // Arrange
        FaitSiem fait = FaitSiem.echoue(CategorieSiem.ACCES, "acces-refuse").avec(FaitSiem.LOCATAIRE, "tenant-1")
                .avec(FaitSiem.ACTEUR, "sujet-1");
        JournalCapture capture = JournalCapture.de(JournalSiem.class);

        // Act
        journal.consigner(fait);

        // Assert
        capture.close();
        ILoggingEvent ligne = capture.lignes().getFirst();
        assertThat(capture.lignes()).hasSize(1);
        assertThat(ligne.getLevel()).isEqualTo(Level.INFO);
        assertThat(ligne.getMarkerList()).containsExactly(JournalSiem.ETIQUETTE);
        assertThat(ligne.getFormattedMessage()).isEqualTo("Fait de sécurité : acces-refuse");
        assertThat(JournalCapture.champs(ligne)).isEqualTo(Map.of("event.kind", "event", "event.category", "iam",
                "event.action", "acces-refuse", "event.outcome", "failure", "organization.id", "tenant-1", "user.id", "sujet-1"));
    }

    @Test
    void doitMarquerUnFaitReussi() {
        // Arrange
        JournalCapture capture = JournalCapture.de(JournalSiem.class);

        // Act
        journal.consigner(FaitSiem.reussi(CategorieSiem.DONNEES, "export-nominatif"));

        // Assert
        capture.close();
        assertThat(JournalCapture.champs(capture.lignes().getFirst())).containsEntry("event.outcome", "success")
                .containsEntry("event.category", "database").hasSize(4);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void doitIgnorerUnChampSansValeur(String valeur) {
        // Arrange
        FaitSiem fait = FaitSiem.reussi(CategorieSiem.PROCESSUS, "action");

        // Act
        FaitSiem complete = fait.avec(FaitSiem.ACTEUR, valeur);

        // Assert
        assertThat(complete).isSameAs(fait);
    }

    @Test
    void doitGarderLeFaitDOrigineInchangeQuandUnChampEstAjoute() {
        // Arrange
        FaitSiem fait = FaitSiem.reussi(CategorieSiem.INTRUSION, "action");

        // Act
        FaitSiem complete = fait.avec("event.id", "e-1");

        // Assert
        assertThat(fait.champs()).isEmpty();
        assertThat(complete.champs()).containsExactly(Map.entry("event.id", "e-1"));
    }

    @Test
    void doitRefuserDeModifierLesChampsDUnFait() {
        // Arrange
        FaitSiem fait = FaitSiem.reussi(CategorieSiem.AUTHENTIFICATION, "action").avec("event.id", "e-1");

        // Act & Assert
        assertThatThrownBy(() -> fait.champs().put("user.id", "x")).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void doitExigerUneCategorie() {
        // Act & Assert
        assertThatThrownBy(() -> FaitSiem.reussi(null, "action")).isInstanceOf(NullPointerException.class).hasMessage("categorie");
    }

    @Test
    void doitExigerUneAction() {
        // Act & Assert
        assertThatThrownBy(() -> FaitSiem.echoue(CategorieSiem.ACCES, null)).isInstanceOf(NullPointerException.class).hasMessage("action");
    }

    @ParameterizedTest
    @ValueSource(strings = {"AUTHENTIFICATION:authentication", "ACCES:iam", "DONNEES:database", "INTRUSION:intrusion_detection",
        "PROCESSUS:process"})
    void doitDonnerLaCategorieEcs(String correspondance) {
        // Arrange
        String[] parties = correspondance.split(":");

        // Act
        String ecs = CategorieSiem.valueOf(parties[0]).ecs();

        // Assert
        assertThat(ecs).isEqualTo(parties[1]);
    }

    @Test
    void doitRendreLEntreeEnJsonEcsAvecLeServiceEtLEnvironnementDeLaConfiguration() throws IOException {
        // Arrange
        StructuredLogEncoder encodeur = encodeurEcs();
        JournalCapture capture = JournalCapture.de(JournalSiem.class);
        journal.consigner(FaitSiem.echoue(CategorieSiem.AUTHENTIFICATION, "authentification-refusee").avec("http.request.method", "GET"));
        capture.close();

        // Act
        String entree = new String(encodeur.encode(capture.lignes().getFirst()), StandardCharsets.UTF_8);

        // Assert
        assertThat(entree).startsWith("{").contains("\"tags\":[\"SIEM\"]").contains("\"logger\":\"" + JournalSiem.class.getName() + "\"")
                .contains("\"name\":\"pci-api\"").contains("\"environment\":\"local\"")
                .contains("\"action\":\"authentification-refusee\"").contains("\"outcome\":\"failure\"");
    }

    /** Encodeur ECS de Spring Boot, alimenté par le vrai application.yml (service, environnement par défaut). */
    private static StructuredLogEncoder encodeurEcs() throws IOException {
        StandardEnvironment environnement = new StandardEnvironment();
        new YamlPropertySourceLoader().load("application", new ClassPathResource("application.yml"))
                .forEach(source -> environnement.getPropertySources().addLast(source));
        LoggerContext contexte = new LoggerContext();
        contexte.putObject(Environment.class.getName(), environnement);
        StructuredLogEncoder encodeur = new StructuredLogEncoder();
        encodeur.setContext(contexte);
        encodeur.setFormat("ecs");
        encodeur.start();
        return encodeur;
    }
}
