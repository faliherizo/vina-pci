package ca.vinaitsolution.pci.retention.application.vue;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Masquage du contenu archivé dans sa représentation textuelle. */
class MasquageContenuArchiveTest {

    @Test
    void doitMasquerLeContenu() {
        // Act
        String resultat = new ContenuArchiveVue(new DocumentArchiveVue(UUID.fromString("00000000-0000-4000-8000-000000000001"), "f", "c", UUID.fromString("00000000-0000-4000-8000-000000000001"), Instant.EPOCH, Instant.EPOCH),
                "contenu").toString();

        // Assert
        assertThat(resultat).isEqualTo("ContenuArchiveVue[00000000-0000-4000-8000-000000000001, contenu=***]");
    }
}
