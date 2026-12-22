package ca.vinaitsolution.pci.parcours.infrastructure.persistance.jpa;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Colonnes cliniques d'un séjour : aucune (diagnostic, médecin) n'apparaît dans une trace. */
class ContexteCliniqueJpaTest {

    @Test
    void doitMasquerLesColonnesCliniques() {
        // Arrange
        ContexteCliniqueJpa clinique = new ContexteCliniqueJpa("M1", "Dupont", "MED", "SPEC", "CHIR", "RAISON", "A41.9", "Sepsis", "I10C",
                "ADM", "E", null);

        // Act
        String texte = clinique.toString();

        // Assert
        assertThat(texte).isEqualTo("ContexteCliniqueJpa[***]");
    }
}
