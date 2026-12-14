package ca.vinaitsolution.pci.support;

import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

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
}
