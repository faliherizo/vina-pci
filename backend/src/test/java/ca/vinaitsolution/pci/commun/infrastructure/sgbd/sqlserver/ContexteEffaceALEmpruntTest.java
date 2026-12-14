package ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver;

import org.junit.jupiter.api.Test;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/** L'effacement à l'emprunt enveloppe chaque source de données, une seule fois, et rien d'autre (ST-70 b). */
class ContexteEffaceALEmpruntTest {

    private final ContexteEffaceALEmprunt processeur = new ContexteEffaceALEmprunt();

    @Test
    void doitEnvelopperUneSourceDeDonnees() {
        // Arrange
        DataSource source = mock(DataSource.class);

        // Act
        Object resultat = processeur.postProcessAfterInitialization(source, "dataSource");

        // Assert
        assertThat(resultat).isInstanceOf(SourceEffacantLeContexte.class);
    }

    @Test
    void doitNePasEnvelopperDeuxFois() {
        // Arrange
        SourceEffacantLeContexte source = new SourceEffacantLeContexte(mock(DataSource.class));

        // Act
        Object resultat = processeur.postProcessAfterInitialization(source, "dataSource");

        // Assert
        assertThat(resultat).isSameAs(source);
    }

    @Test
    void doitLaisserLesAutresComposants() {
        // Arrange
        Object composant = new Object();

        // Act
        Object resultat = processeur.postProcessAfterInitialization(composant, "autre");

        // Assert
        assertThat(resultat).isSameAs(composant);
    }
}
