package ca.vinaitsolution.pci.analytique.domaine.valeur;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Borne du nom d'un exercice : 40 caractères acceptés. */
class BornesNomExerciceTest {

    @Test
    void doitAccepterUnNomDeQuaranteCaracteres() {
        // Act
        NomExercice resultat = new NomExercice("e".repeat(40));

        // Assert
        assertThat(resultat).extracting(nom -> nom.valeur().length()).isEqualTo(40);
    }
}
