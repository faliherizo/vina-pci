package ca.vinaitsolution.pci.extraction.api;

import ca.vinaitsolution.pci.extraction.api.dto.CleEmiseReponse;
import ca.vinaitsolution.pci.extraction.api.mappeur.CleExtractionMappeur;
import ca.vinaitsolution.pci.extraction.application.vue.CleEmiseVue;
import ca.vinaitsolution.pci.extraction.doublure.ExtractionFabrique;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** La clé complète n'apparaît que dans le corps de la réponse d'émission, jamais dans une trace. */
class CleExtractionMappeurTest {

    @Test
    void doitRemettreLaCleSansJamaisLaTracer() {
        // Arrange
        CleEmiseVue emise = new CleEmiseVue(UUID.randomUUID(), "pci_ext_cle-fictive", ExtractionFabrique.ECHEANCE);

        // Act
        CleEmiseReponse reponse = CleExtractionMappeur.emise(emise);

        // Assert
        assertThat(reponse.cle()).isEqualTo("pci_ext_cle-fictive");
        assertThat(reponse.toString()).doesNotContain("pci_ext_cle-fictive").contains(emise.id().toString());
    }
}
