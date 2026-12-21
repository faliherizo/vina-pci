package ca.vinaitsolution.pci.audit.application.vue;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Empreinte du fichier exporté : calculée sur le nom, le format et le contenu. */
class EmpreinteFichierJournalTest {

    @Test
    void doitCalculerLEmpreinteSurNomFormatEtContenu() {
        // Act
        int resultat = new FichierJournalVue("journal.csv", "CSV", new byte[] {1, 2, 3}).hashCode();

        // Assert
        assertThat(resultat).isEqualTo(-1_532_702_039);
    }
}
