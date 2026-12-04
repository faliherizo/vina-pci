package ca.vinaitsolution.pci.commun.infrastructure.sgbd;

import ca.vinaitsolution.pci.commun.infrastructure.proprietes.ProprietesSgbd;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/** Le moteur déclaré doit correspondre à l'URL de connexion (ADR 0039) ; PostgreSQL par défaut. */
class CoherenceSgbdTest {

    @Test
    void doitAccepterLUrlDuMoteurDeclare() {
        // Arrange
        ProprietesSgbd proprietes = new ProprietesSgbd(ProprietesSgbd.Moteur.SQLSERVER);

        // Act
        CoherenceSgbd coherence = new CoherenceSgbd(proprietes, "jdbc:sqlserver://hote:1433;databaseName=pci");

        // Assert
        assertThat(coherence).isNotNull();
    }

    @Test
    void doitRefuserUnMoteurQuiNeCorrespondPasALUrl() {
        // Arrange
        ProprietesSgbd proprietes = new ProprietesSgbd(ProprietesSgbd.Moteur.ORACLE);

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> new CoherenceSgbd(proprietes, "jdbc:postgresql://hote/pci"))
                .withMessageContaining("ORACLE");
    }

    @Test
    void doitRetenirPostgresqlParDefaut() {
        // Arrange
        ProprietesSgbd.Moteur absent = null;

        // Act
        ProprietesSgbd proprietes = new ProprietesSgbd(absent);

        // Assert
        assertThat(proprietes.moteur()).isEqualTo(ProprietesSgbd.Moteur.POSTGRESQL);
    }

    @Test
    void doitRefuserUneUrlAbsente() {
        // Arrange
        String url = null;

        // Act
        boolean designe = ProprietesSgbd.Moteur.POSTGRESQL.designe(url);

        // Assert
        assertThat(designe).isFalse();
    }
}
