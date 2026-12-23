package ca.vinaitsolution.pci.extraction.application.vue;

import ca.vinaitsolution.pci.extraction.application.commande.VerifierCleExtractionCommande;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Masquage de la clé d'extraction dans les représentations textuelles (aucun secret dans un journal). */
class MasquageCleExtractionTest {

    @Test
    void doitMasquerLaCleEmise() {
        // Act
        String resultat = new CleEmiseVue(UUID.fromString("00000000-0000-4000-8000-000000000001"), "secret", Instant.EPOCH).toString();

        // Assert
        assertThat(resultat).isEqualTo("CleEmiseVue[id=00000000-0000-4000-8000-000000000001, cle=***, expireLe=1970-01-01T00:00:00Z]");
    }

    @Test
    void doitMasquerLaCleAVerifier() {
        // Act
        String resultat = new VerifierCleExtractionCommande("secret").toString();

        // Assert
        assertThat(resultat).isEqualTo("VerifierCleExtractionCommande[***]");
    }
}
