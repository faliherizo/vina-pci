package ca.vinaitsolution.pci.integration.domaine.valeur;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Bornes du nom d'un connecteur : 2 et 100 caractères acceptés. */
class BornesNomConnecteurTest {

    @Test
    void doitAccepterUnNomDeConnecteurDeLongueurMinimale() {
        // Act
        NomConnecteur resultat = new NomConnecteur("x".repeat(2));

        // Assert
        assertThat(resultat).extracting(v -> v.valeur().length()).isEqualTo(2);
    }

    @Test
    void doitAccepterUnNomDeConnecteurDeLongueurMaximale() {
        // Act
        NomConnecteur resultat = new NomConnecteur("x".repeat(100));

        // Assert
        assertThat(resultat).extracting(v -> v.valeur().length()).isEqualTo(100);
    }
}
