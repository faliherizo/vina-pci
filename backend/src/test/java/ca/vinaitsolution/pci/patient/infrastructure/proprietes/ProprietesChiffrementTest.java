package ca.vinaitsolution.pci.patient.infrastructure.proprietes;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** Clés maîtresses de 256 bits exactement : absentes ou d'une autre longueur, l'application ne démarre pas. */
class ProprietesChiffrementTest {

    private static final String MAITRESSE = cle(32, 1);
    private static final String EMPREINTE = cle(32, 2);

    private static String cle(int octets, int motif) {
        byte[] valeur = new byte[octets];
        Arrays.fill(valeur, (byte) motif);
        return Base64.getEncoder().encodeToString(valeur);
    }

    @Test
    void doitRendreLesOctetsDecodesDeChaqueCle() {
        // Act
        ProprietesChiffrement proprietes = new ProprietesChiffrement(MAITRESSE, EMPREINTE);

        // Assert
        assertThat(proprietes.octetsCleMaitresse()).hasSize(32).containsOnly(1);
        assertThat(proprietes.octetsCleEmpreinte()).hasSize(32).containsOnly(2);
    }

    @Test
    void doitRefuserUneCleMaitresseAbsente() {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new ProprietesChiffrement(null, EMPREINTE))
                .withMessageStartingWith("pci.chiffrement.cle-maitresse");
    }

    @Test
    void doitRefuserUneCleDEmpreinteDeTrenteEtUnOctets() {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new ProprietesChiffrement(MAITRESSE, cle(31, 2)))
                .withMessageStartingWith("pci.chiffrement.cle-empreinte");
    }
}
