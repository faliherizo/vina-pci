package ca.vinaitsolution.pci.integration.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.domaine.service.AnalyseurHl7;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageFusion;
import ca.vinaitsolution.pci.integration.domaine.valeur.PatientTransmis;
import ca.vinaitsolution.pci.integration.doublure.Hl7Fabrique;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Analyse d'une fusion A40 (ST-38, R-1) : PID = survivant, MRG-1 = identifiants du dossier absorbé, PV1 facultatif. */
class AnalyseurFusionTest {

    @Test
    void doitLireUneFusionSansVisite() {
        // Arrange
        String brut = Hl7Fabrique.adt("A40", "MSG-F1").identifiants("H-123^^^HULL^MR").fusion("H-999^^^HULL^MR~TREJ0000^^^RAMQ^JHN");

        // Act
        MessageFusion message = (MessageFusion) AnalyseurHl7.analyser(brut);

        // Assert
        assertThat(message.evenement()).isEqualTo("A40");
        assertThat(message.controle()).isEqualTo("MSG-F1");
        assertThat(message.survivant().identifiants()).containsExactly(new PatientTransmis.Identifiant("H-123", "MR"));
        assertThat(message.absorbe()).containsExactly(new PatientTransmis.Identifiant("H-999", "MR"),
                new PatientTransmis.Identifiant("TREJ0000", "JHN"));
    }

    @Test
    void doitIgnorerUneRepetitionMrgSansValeur() {
        // Arrange
        String brut = Hl7Fabrique.adt("A40", "MSG-F2").fusion("~H-999^^^HULL^MR");

        // Act
        MessageFusion message = (MessageFusion) AnalyseurHl7.analyser(brut);

        // Assert
        assertThat(message.absorbe()).containsExactly(new PatientTransmis.Identifiant("H-999", "MR"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "^^^HULL^MR", "~"})
    void doitRefuserUneFusionSansIdentifiantAbsorbe(String mrg1) {
        // Arrange
        String brut = Hl7Fabrique.adt("A40", "MSG-F3").fusion(mrg1);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> AnalyseurHl7.analyser(brut));
    }

    @Test
    void doitRefuserUneFusionSansSegmentMrg() {
        // Arrange
        Hl7Fabrique fabrique = Hl7Fabrique.adt("A40", "MSG-F4");
        String brut = String.join("\r", fabrique.entete(), "PID|1||H-123^^^HULL^MR||Tremblay^Jeanne||19850412|F");

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> AnalyseurHl7.analyser(brut));
    }

    @Test
    void doitTaireLesValeursDIdentifiantDansLaRepresentationTextuelle() {
        // Arrange
        String brut = Hl7Fabrique.adt("A40", "MSG-F3").identifiants("H-123^^^HULL^MR").fusion("H-999^^^HULL^MR~TREJ0000^^^RAMQ^JHN");
        MessageFusion message = (MessageFusion) AnalyseurHl7.analyser(brut);

        // Act
        String texte = message.toString();

        // Assert
        assertThat(texte).contains("A40", "MSG-F3", "codeHl7=JHN").doesNotContain("H-123", "H-999", "TREJ0000", "Tremblay");
    }
}
