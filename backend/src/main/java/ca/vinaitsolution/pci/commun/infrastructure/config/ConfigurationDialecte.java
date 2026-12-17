package ca.vinaitsolution.pci.commun.infrastructure.config;

import ca.vinaitsolution.pci.commun.infrastructure.sgbd.postgresql.DialectePostgresql;
import ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver.DialecteSqlServer;
import org.hibernate.dialect.Dialect;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolutionInfo;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolver;

/**
 * Choisit le dialecte de la plateforme d'après le moteur annoncé par le pilote JDBC (propriété {@code hibernate.dialect_resolvers}) ;
 * un autre moteur revient à la détection standard d'Hibernate, dont le dialecte n'ajoute pas la clé de partition à la clé primaire.
 */
public class ConfigurationDialecte implements DialectResolver {

    @Override
    public Dialect resolveDialect(DialectResolutionInfo info) {
        String moteur = info.getDatabaseName();
        if ("PostgreSQL".equals(moteur)) {
            return new DialectePostgresql(info);
        }
        if (moteur != null && moteur.startsWith("Microsoft SQL Server")) {
            return new DialecteSqlServer(info);
        }
        return null;
    }
}
