package ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver;

import ca.vinaitsolution.pci.commun.infrastructure.locataire.ContexteSession;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.ContexteSessionContrat;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.VariableSession;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.mssqlserver.MSSQLServerContainer;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/**
 * Contrat de {@link ContexteSession} contre SQL Server 2022 réel (ADR 0063). Une <strong>seule connexion</strong> sert toutes les
 * transactions, comme une connexion rendue au pool puis reprise : c'est là qu'un contexte de session oublié fuirait d'un tenant à
 * l'autre.
 */
@Tag(IntegrationPostgres.ETIQUETTE)
class ContexteSessionSqlServerTest implements ContexteSessionContrat {

    private static final Map<VariableSession, String> CLES = Map.of(
            VariableSession.LOCATAIRE, "app.locataire_id",
            VariableSession.PORTEE, "app.portee");

    private static final MSSQLServerContainer SQL_SERVER = demarrer();
    private static final SingleConnectionDataSource CONNEXION = new SingleConnectionDataSource(
            SQL_SERVER.getJdbcUrl(), SQL_SERVER.getUsername(), SQL_SERVER.getPassword(), true);
    private static final JdbcClient JDBC = JdbcClient.create(CONNEXION);
    private static final TransactionTemplate TRANSACTION = new TransactionTemplate(new DataSourceTransactionManager(CONNEXION));

    private final ContexteSession session = new ContexteSessionSqlServer(JDBC);

    @Override
    public ContexteSession session() {
        return session;
    }

    @Override
    public TransactionTemplate transaction() {
        return TRANSACTION;
    }

    @Override
    public String lire(VariableSession variable) {
        return JDBC.sql("SELECT CAST(SESSION_CONTEXT(:cle) AS NVARCHAR(64))").param("cle", CLES.get(variable))
                .query(String.class).optional().orElse(null);
    }

    @Test
    void doitOublierLaVariableApresUneAnnulation() {
        // Arrange
        String locataire = UUID.randomUUID().toString();
        TRANSACTION.executeWithoutResult(statut -> {
            session.declarer(VariableSession.LOCATAIRE, locataire);
            statut.setRollbackOnly();
        });

        // Act
        String lue = TRANSACTION.execute(statut -> lire(VariableSession.LOCATAIRE));

        // Assert
        assertThat(lue).isNull();
    }

    @Test
    void doitRefuserUneDeclarationHorsTransaction() {
        // Arrange
        String locataire = UUID.randomUUID().toString();

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> session.declarer(VariableSession.LOCATAIRE, locataire))
                .withMessageContaining("hors transaction");
    }

    private static MSSQLServerContainer demarrer() {
        MSSQLServerContainer conteneur = new MSSQLServerContainer("mcr.microsoft.com/mssql/server:2022-latest").acceptLicense();
        conteneur.start();
        return conteneur;
    }
}
