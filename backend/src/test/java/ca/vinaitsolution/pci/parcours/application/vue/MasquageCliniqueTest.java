package ca.vinaitsolution.pci.parcours.application.vue;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/** Masquage du diagnostic (renseignement de santé) dans les représentations textuelles. */
class MasquageCliniqueTest {

    @Test
    void doitMasquerLaClinique() {
        // Act
        String resultat = CliniqueVue.VIDE.toString();

        // Assert
        assertThat(resultat).isEqualTo("CliniqueVue[diagnostic=***]");
    }

    @Test
    void doitMasquerLeDiagnosticDeLaClinique() {
        // Act
        String resultat = new CliniqueVue.DiagnosticVue("A41", "Sepsis", "CIM-10").toString();

        // Assert
        assertThat(resultat).isEqualTo("DiagnosticVue[***]");
    }

    @Test
    void doitMasquerLaCompletion() {
        // Act
        String resultat = new CompletionVue("hull", "V-1", "ADT", new CompletionVue.Clinique(Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty())).toString();

        // Assert
        assertThat(resultat).isEqualTo("CompletionVue[installationId=hull, clinique=***]");
    }

    @Test
    void doitMasquerLeDiagnosticDeLaCompletion() {
        // Act
        String resultat = new CompletionVue.Diagnostic("A41", "Sepsis", "CIM-10").toString();

        // Assert
        assertThat(resultat).isEqualTo("Diagnostic[***]");
    }
}
