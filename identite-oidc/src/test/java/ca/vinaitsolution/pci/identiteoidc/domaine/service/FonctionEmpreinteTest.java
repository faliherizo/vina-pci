package ca.vinaitsolution.pci.identiteoidc.domaine.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

class FonctionEmpreinteTest {

    @Test
    void doitCalculerLEmpreinteSha256DeReferenceEnHexadecimalMinuscule() {
        // Arrange
        FonctionEmpreinte empreinte = FonctionEmpreinte.sha256();

        // Act
        String calculee = empreinte.calculer("abc");

        // Assert
        assertThat(calculee).isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
        assertThat(empreinte.algorithme()).isEqualTo("SHA-256");
    }

    @Test
    void doitEncoderLeTexteEnUtf8CommeLeNavigateur() {
        // Arrange
        FonctionEmpreinte empreinte = FonctionEmpreinte.sha256();

        // Act
        String calculee = empreinte.calculer("é");

        // Assert
        assertThat(calculee).isEqualTo("4a99557e4033c3539de2eb65472017cad5f9557f7a0625a09f1c3f6e2ba69c4c");
    }

    @Test
    void doitComparerDeuxEmpreintes() {
        // Arrange
        String une = FonctionEmpreinte.sha256().calculer("abc");

        // Act
        boolean egales = FonctionEmpreinte.egales(une, FonctionEmpreinte.sha256().calculer("abc"));
        boolean differentes = FonctionEmpreinte.egales(une, FonctionEmpreinte.sha256().calculer("abd"));

        // Assert
        assertThat(egales).isTrue();
        assertThat(differentes).isFalse();
    }

    @Test
    void doitSignalerDesLaConstructionUnAlgorithmeIndisponible() {
        // Arrange
        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> new FonctionEmpreinte("SHA-INCONNU"))
            .withMessageContaining("SHA-INCONNU");
    }
}
