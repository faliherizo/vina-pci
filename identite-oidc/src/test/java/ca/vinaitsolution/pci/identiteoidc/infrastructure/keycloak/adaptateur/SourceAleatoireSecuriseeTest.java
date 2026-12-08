package ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur;

import org.junit.jupiter.api.Test;

import java.security.SecureRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class SourceAleatoireSecuriseeTest {

    @Test
    void doitRendreLeNombreDOctetsDemandesEtDeuxTiragesDistincts() {
        // Arrange
        SourceAleatoireSecurisee source = new SourceAleatoireSecurisee();

        // Act
        byte[] premier = source.octets(16);
        byte[] second = source.octets(16);

        // Assert
        assertThat(premier).hasSize(16);
        assertThat(premier).isNotEqualTo(second);
    }

    @Test
    void doitTirerUnEntierDansLIntervalleDemande() {
        // Arrange
        SourceAleatoireSecurisee source = new SourceAleatoireSecurisee(new SecureRandom());

        // Act
        int unique = source.entier(1);
        int tire = source.entier(100_001);

        // Assert
        assertThat(unique).isZero();
        assertThat(tire).isBetween(0, 100_000);
    }

    @Test
    void doitExigerUnGenerateur() {
        // Arrange
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new SourceAleatoireSecurisee(null));
    }
}
