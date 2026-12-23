package ca.vinaitsolution.pci.soutien.infrastructure.proprietes;

import org.junit.jupiter.api.Test;

import java.time.ZoneId;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

/** Propriétés du module soutien : fuseau de l'établissement (Toronto à défaut) et clé maîtresse rendue en octets, jamais tracée. */
class ProprietesSoutienTest {

    @Test
    void doitPrendreLeFuseauDeTorontoADefaut() {
        // Act
        ZoneId fuseau = new ProprietesSoutien(null).fuseau();

        // Assert
        assertThat(fuseau).isEqualTo(ZoneId.of("America/Toronto"));
    }

    @Test
    void doitGarderLeFuseauConfigure() {
        // Act
        ZoneId fuseau = new ProprietesSoutien(ZoneId.of("America/Vancouver")).fuseau();

        // Assert
        assertThat(fuseau).isEqualTo(ZoneId.of("America/Vancouver"));
    }

    @Test
    void doitRendreLesOctetsDeLaCleMaitresseSansLaTracer() {
        // Arrange
        byte[] octets = new byte[32];
        octets[0] = 7;
        ProprietesChiffrementSoutien proprietes = new ProprietesChiffrementSoutien(Base64.getEncoder().encodeToString(octets));

        // Act
        byte[] lus = proprietes.octetsCleMaitresse();

        // Assert
        assertThat(lus).isEqualTo(octets);
        assertThat(proprietes).hasToString("ProprietesChiffrementSoutien[cleMaitresse=***]");
    }
}
