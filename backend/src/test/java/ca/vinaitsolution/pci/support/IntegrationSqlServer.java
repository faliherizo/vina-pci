package ca.vinaitsolution.pci.support;

import ca.vinaitsolution.pci.commun.infrastructure.locataire.VariableSession;
import ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver.ContexteSessionSqlServer;
import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;
import java.util.function.Function;

/**
 * L'API complète démarrée sur SQL Server (ST-70 c, ADR 0067) : rôle applicatif réel soumis aux politiques de sécurité, base migrée
 * par {@link BaseSqlServer} avec le propriétaire. Les suites de contrat d'un module migré s'y exécutent comme sur PostgreSQL.
 */
@Tag(IntegrationPostgres.ETIQUETTE)
@SpringBootTest
@ActiveProfiles("test")
public abstract class IntegrationSqlServer {

    @DynamicPropertySource
    static void baseDeDonnees(DynamicPropertyRegistry registre) {
        registre.add("pci.sgbd.moteur", () -> "sqlserver");
        // Réglage de production (ADR 0067) : paramètres en VARCHAR, comme les colonnes UTF-8, pour que les index servent.
        registre.add("spring.datasource.url", () -> BaseSqlServer.url() + ";sendStringParametersAsUnicode=false");
        registre.add("spring.datasource.username", () -> BaseSqlServer.APPLICATION);
        registre.add("spring.datasource.password", BaseSqlServer::motDePasseApplication);
        // Schéma déjà migré par BaseSqlServer, avec le propriétaire et le changelog SQL Server.
        registre.add("spring.liquibase.enabled", () -> "false");
    }

    /**
     * Accès direct du propriétaire aux tables d'un tenant, pour préparer ou relire une donnée hors des ports : la politique de sécurité
     * s'applique aussi au propriétaire, le contexte du tenant est donc posé dans la transaction, comme le fait l'application.
     */
    protected static <T> T enTenant(UUID locataire, Function<JdbcClient, T> action) {
        JdbcClient proprietaire = JdbcClient.create(BaseSqlServer.proprietaire());
        return new TransactionTemplate(new DataSourceTransactionManager(BaseSqlServer.proprietaire())).execute(statut -> {
            new ContexteSessionSqlServer(proprietaire).declarer(VariableSession.LOCATAIRE, locataire.toString());
            return action.apply(proprietaire);
        });
    }
}
