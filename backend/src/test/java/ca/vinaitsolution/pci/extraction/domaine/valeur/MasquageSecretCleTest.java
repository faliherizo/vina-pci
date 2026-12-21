package ca.vinaitsolution.pci.extraction.domaine.valeur;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Masquage du secret d'une clé d'extraction dans sa représentation textuelle. */
class MasquageSecretCleTest {

    @Test
    void doitMasquerLeSecret() {
        // Act
        String resultat = new SecretCle("secret").toString();

        // Assert
        assertThat(resultat).isEqualTo("SecretCle[***]");
    }
}
