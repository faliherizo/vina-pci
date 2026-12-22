package ca.vinaitsolution.pci.incident.infrastructure.proprietes;

import ca.vinaitsolution.pci.incident.domaine.valeur.SeuilsDetection;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class ProprietesDetectionTest {

    @Test
    void doitRendreLesSeuilsDeLaPlateforme() {
        // Act
        SeuilsDetection seuils = new ProprietesDetection(5, Duration.ofMinutes(10)).seuils();

        // Assert
        assertThat(seuils).isEqualTo(new SeuilsDetection(5, Duration.ofMinutes(10)));
    }
}
