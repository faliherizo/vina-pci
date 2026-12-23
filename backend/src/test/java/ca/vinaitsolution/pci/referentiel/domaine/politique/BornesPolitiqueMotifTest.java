package ca.vinaitsolution.pci.referentiel.domaine.politique;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/** Borne du motif de validation : la longueur maximale est acceptée. */
class BornesPolitiqueMotifTest {

    @Test
    void doitAccepterUnMotifDeLongueurMaximale() {
        // Act
        boolean resultat = new PolitiqueMotif().accepteParametre(Optional.of("a".repeat(PolitiqueMotif.LONGUEUR_MAXIMALE)));

        // Assert
        assertThat(resultat).isTrue();
    }
}
