package ca.vinaitsolution.pci.commun.domaine.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** ADR 0069 : une modification concurrente non rejouable est un conflit (409) au code stable. */
class ModificationConcurrenteTest {

    @Test
    void doitPorterLeCodeStableDUnConflit() {
        // Act
        ModificationConcurrente conflit = new ModificationConcurrente();

        // Assert
        assertThat(conflit).isInstanceOf(ConflitMetier.class);
        assertThat(conflit.code()).isEqualTo("commun.concurrence.modification-concurrente");
    }
}
