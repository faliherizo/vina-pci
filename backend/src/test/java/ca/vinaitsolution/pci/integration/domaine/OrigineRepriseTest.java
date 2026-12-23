package ca.vinaitsolution.pci.integration.domaine;

import ca.vinaitsolution.pci.integration.domaine.valeur.OrigineReprise;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/** Origine d'une donnée reprise (ST-49) : ni les notes ni le résultat du prélèvement n'apparaissent dans une trace. */
class OrigineRepriseTest {

    @Test
    void doitMasquerLesNotesEtLePrelevement() {
        // Arrange
        OrigineReprise.Prelevement prelevement = new OrigineReprise.Prelevement(LocalDate.parse("2026-02-28"), "SARM positif");
        OrigineReprise origine = new OrigineReprise(Optional.of("Patient de la chambre 12"), Optional.of(prelevement));

        // Act
        String texte = origine.toString();

        // Assert
        assertThat(texte).isEqualTo("OrigineReprise[***]");
        assertThat(prelevement).hasToString("Prelevement[***]");
    }
}
