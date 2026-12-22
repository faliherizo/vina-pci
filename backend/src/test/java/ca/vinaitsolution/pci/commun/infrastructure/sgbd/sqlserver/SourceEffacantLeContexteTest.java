package ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver;

import ca.vinaitsolution.pci.support.BaseSqlServer;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Seconde défense (ST-70 b, ADR 0067) contre SQL Server réel : une connexion rendue au pool avec un tenant dans son contexte en
 * ressort sans lui. Le pool n'a qu'une connexion, reprise d'un emprunt à l'autre.
 */
@Tag(IntegrationPostgres.ETIQUETTE)
class SourceEffacantLeContexteTest {

    private static final String LIRE = "SELECT CAST(SESSION_CONTEXT(N'%s') AS NVARCHAR(64))";
    private static final HikariDataSource POOL = BaseSqlServer.nouveauPoolApplication(1);
    private final DataSource source = new SourceEffacantLeContexte(POOL);

    @AfterAll
    static void fermer() {
        POOL.close();
    }

    @Test
    void doitEffacerLeTenantLaisseSurUneConnexionRendueAuPool() throws SQLException {
        // Arrange
        laisserDansLeContexte("app.locataire_id", UUID.randomUUID().toString());

        // Act
        String lu = lireApresEmprunt("app.locataire_id");

        // Assert
        assertThat(lu).isNull();
    }

    @Test
    void doitEffacerLaPorteeLaisseeSurUneConnexionRendueAuPool() throws SQLException {
        // Arrange
        laisserDansLeContexte("app.portee", "plateforme");

        // Act
        String lu = lireApresEmprunt("app.portee");

        // Assert
        assertThat(lu).isNull();
    }

    @Test
    void doitRendreLaConnexionEtPropagerLErreurSiLEffacementEchoue() throws SQLException {
        // Arrange
        DataSource cible = mock(DataSource.class);
        Connection connexion = mock(Connection.class);
        when(cible.getConnection()).thenReturn(connexion);
        when(connexion.createStatement()).thenThrow(new SQLException("connexion rompue"));
        DataSource effacante = new SourceEffacantLeContexte(cible);

        // Act
        Throwable erreur = catchThrowable(effacante::getConnection);

        // Assert
        assertThat(erreur).isInstanceOf(SQLException.class).hasMessage("connexion rompue");
        verify(connexion).close();
    }

    @Test
    void doitEffacerAussiAvecDesIdentifiantsExplicites() throws SQLException {
        // Arrange
        DataSource cible = mock(DataSource.class);
        Connection connexion = mock(Connection.class);
        Statement instruction = mock(Statement.class);
        when(cible.getConnection("u", "p")).thenReturn(connexion);
        when(connexion.createStatement()).thenReturn(instruction);

        // Act
        Connection rendue = new SourceEffacantLeContexte(cible).getConnection("u", "p");

        // Assert
        assertThat(rendue).isSameAs(connexion);
        verify(instruction).execute(ContexteSessionSqlServer.EFFACER);
    }

    @Test
    void doitRendreLaConnexionEmprunteeApresLAvoirEffacee() throws SQLException {
        // Arrange
        DataSource cible = mock(DataSource.class);
        Connection connexion = mock(Connection.class);
        Statement instruction = mock(Statement.class);
        when(cible.getConnection()).thenReturn(connexion);
        when(connexion.createStatement()).thenReturn(instruction);

        // Act
        Connection rendue = new SourceEffacantLeContexte(cible).getConnection();

        // Assert
        assertThat(rendue).isSameAs(connexion);
        verify(instruction).execute(ContexteSessionSqlServer.EFFACER);
    }

    private static void laisserDansLeContexte(String cle, String valeur) throws SQLException {
        try (Connection connexion = POOL.getConnection(); Statement instruction = connexion.createStatement()) {
            instruction.execute("EXEC sp_set_session_context @key = N'" + cle + "', @value = N'" + valeur + "'");
        }
    }

    private String lireApresEmprunt(String cle) throws SQLException {
        try (Connection connexion = source.getConnection(); Statement instruction = connexion.createStatement();
             ResultSet resultat = instruction.executeQuery(LIRE.formatted(cle))) {
            resultat.next();
            return resultat.getString(1);
        }
    }
}
