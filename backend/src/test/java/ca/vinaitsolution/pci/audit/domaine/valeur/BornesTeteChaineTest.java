package ca.vinaitsolution.pci.audit.domaine.valeur;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Borne de la tête de chaîne : le rang 0 est admis. */
class BornesTeteChaineTest {

    @Test
    void doitAccepterLeRangZero() {
        // Act
        TeteChaine resultat = new TeteChaine(0, "e");

        // Assert
        assertThat(resultat).extracting(TeteChaine::rang).isEqualTo(0L);
    }
}
