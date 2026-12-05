package ca.vinaitsolution.pci.integration.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.domaine.service.AnalyseurHl7;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageActes;
import ca.vinaitsolution.pci.integration.domaine.valeur.PatientTransmis;
import ca.vinaitsolution.pci.integration.doublure.ActesFabrique;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static ca.vinaitsolution.pci.integration.doublure.ActesFabrique.MOMENT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Analyse d'un message d'actes {@code BAR^P12} (ST-46, R-1) : un acte par PR1 ; un acte incomplet rend le message illisible. */
class AnalyseurActesTest {

    @Test
    void doitLireChaqueActeAvecSonCodeSonMomentEtSonChirurgien() {
        // Arrange
        String brut = ActesFabrique.message("P12", "MSG-A1", ActesFabrique.pr1("1VA53LA", MOMENT, "CH-12^Lavoie^Marc"),
                ActesFabrique.pr1("1PZ21HQ", "202611031015", ""));

        // Act
        MessageActes message = (MessageActes) AnalyseurHl7.analyser(brut);

        // Assert
        assertThat(message.evenement()).isEqualTo("P12");
        assertThat(message.controle()).isEqualTo("MSG-A1");
        assertThat(message.patient().identifiants()).containsExactly(new PatientTransmis.Identifiant("H-123", "MR"));
        assertThat(message.etablissement()).contains("HULL");
        assertThat(message.actes()).containsExactly(
                new MessageActes.Acte("1VA53LA", LocalDateTime.parse("2026-11-02T08:30"), Optional.of("CH-12")),
                new MessageActes.Acte("1PZ21HQ", LocalDateTime.parse("2026-11-03T10:15"), Optional.empty()));
    }

    @Test
    void doitLireUnMessageSansVisiteSansEtablissement() {
        // Arrange
        String brut = ActesFabrique.sansVisite("MSG-A2", ActesFabrique.pr1(" 1VA53LA ", MOMENT, " CH-12 "));

        // Act
        MessageActes message = (MessageActes) AnalyseurHl7.analyser(brut);

        // Assert
        assertThat(message.etablissement()).isEmpty();
        assertThat(message.actes()).containsExactly(
                new MessageActes.Acte("1VA53LA", LocalDateTime.parse("2026-11-02T08:30"), Optional.of("CH-12")));
    }

    @Test
    void doitRefuserUnMessageSansActe() {
        // Arrange
        String brut = ActesFabrique.message("P12", "MSG-A3");

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> AnalyseurHl7.analyser(brut));
    }

    @Test
    void doitAccepterLeNombreMaximalDActes() {
        // Arrange
        String brut = ActesFabrique.message("P12", "MSG-A4", Collections.nCopies(50, ActesFabrique.pr1("1VA53LA", MOMENT, ""))
                .toArray(String[]::new));

        // Act
        MessageActes message = (MessageActes) AnalyseurHl7.analyser(brut);

        // Assert
        assertThat(message.actes()).hasSize(50);
    }

    @Test
    void doitRefuserUnMessageDePlusDeCinquanteActes() {
        // Arrange
        String brut = ActesFabrique.message("P12", "MSG-A5", Collections.nCopies(51, ActesFabrique.pr1("1VA53LA", MOMENT, ""))
                .toArray(String[]::new));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> AnalyseurHl7.analyser(brut));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "C23456789012345678901"})
    void doitRefuserUnCodeDActeAbsentOuTropLong(String code) {
        // Arrange
        String brut = ActesFabrique.message("P12", "MSG-A6", ActesFabrique.pr1(code, MOMENT, ""));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> AnalyseurHl7.analyser(brut));
    }

    @Test
    void doitAccepterUnCodeEtUnChirurgienALeurLongueurMaximale() {
        // Arrange
        String code = "C".repeat(20);
        String chirurgien = "H".repeat(40);
        String brut = ActesFabrique.message("P12", "MSG-A7", ActesFabrique.pr1(code, MOMENT, chirurgien));

        // Act
        MessageActes message = (MessageActes) AnalyseurHl7.analyser(brut);

        // Assert
        assertThat(message.actes()).containsExactly(
                new MessageActes.Acte(code, LocalDateTime.parse("2026-11-02T08:30"), Optional.of(chirurgien)));
    }

    @Test
    void doitRefuserUnChirurgienTropLong() {
        // Arrange
        String brut = ActesFabrique.message("P12", "MSG-A8", ActesFabrique.pr1("1VA53LA", MOMENT, "H".repeat(41)));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> AnalyseurHl7.analyser(brut));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "2026110208", "2026AB020830"})
    void doitRefuserUnMomentDActeIllisible(String moment) {
        // Arrange
        String brut = ActesFabrique.message("P12", "MSG-A9", ActesFabrique.pr1("1VA53LA", moment, ""));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> AnalyseurHl7.analyser(brut));
    }

    @Test
    void doitTaireLesValeursDIdentifiantDansLaRepresentationTextuelle() {
        // Arrange
        MessageActes message = (MessageActes) AnalyseurHl7.analyser(ActesFabrique.message("P12", "MSG-A10",
                ActesFabrique.pr1("1VA53LA", MOMENT, "")));

        // Act
        String texte = message.toString();

        // Assert
        assertThat(texte).contains("P12", "MSG-A10", "1VA53LA").doesNotContain("H-123", "Tremblay");
    }
}
