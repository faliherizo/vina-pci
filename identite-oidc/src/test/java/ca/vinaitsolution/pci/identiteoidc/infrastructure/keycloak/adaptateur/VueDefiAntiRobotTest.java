package ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur;

import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.DefiAntiRobot;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class VueDefiAntiRobotTest {

    @Test
    void doitExposerAuGabaritLAlgorithmeLeSelLEmpreinteEtLaBorneSansFormatageLocal() {
        // Arrange
        DefiAntiRobot defi = new DefiAntiRobot("0a0b", "ffee", 1_000_000, Instant.EPOCH);

        // Act
        VueDefiAntiRobot vue = new VueDefiAntiRobot(defi);

        // Assert
        assertThat(vue.getAlgorithme()).isEqualTo("SHA-256");
        assertThat(vue.getSel()).isEqualTo("0a0b");
        assertThat(vue.getEmpreinte()).isEqualTo("ffee");
        assertThat(vue.getBorne()).isEqualTo("1000000");
    }
}
