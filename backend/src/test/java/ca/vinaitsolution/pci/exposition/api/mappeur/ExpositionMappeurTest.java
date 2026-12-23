package ca.vinaitsolution.pci.exposition.api.mappeur;

import ca.vinaitsolution.pci.exposition.api.dto.DenombrementReponse;
import ca.vinaitsolution.pci.exposition.api.dto.ParametresExpositionReponse;
import ca.vinaitsolution.pci.exposition.application.vue.ParametresExpositionVue;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ExpositionMappeurTest {

    @Test
    void doitRendreLeModeDeDenombrementDeChaqueType() {
        // Arrange
        UUID type = UUID.randomUUID();
        ParametresExpositionVue vue = new ParametresExpositionVue(Optional.empty(), List.of(), List.of(),
                List.of(new ParametresExpositionVue.Denombrement(type, "PAR_PATIENT")),
                new ParametresExpositionVue.Chirurgiens(Optional.empty(), List.of()));

        // Act
        ParametresExpositionReponse reponse = ExpositionMappeur.parametres(vue);

        // Assert
        assertThat(reponse.denombrements()).containsExactly(new DenombrementReponse(type, "PAR_PATIENT"));
    }
}
