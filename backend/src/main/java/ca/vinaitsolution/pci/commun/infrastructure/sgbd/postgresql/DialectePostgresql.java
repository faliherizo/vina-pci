package ca.vinaitsolution.pci.commun.infrastructure.sgbd.postgresql;

import org.hibernate.dialect.PostgreSQLDialect;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolutionInfo;

/**
 * Dialecte PostgreSQL de la plateforme (ADR 0068) : la colonne du tenant, clé de partition des entités ({@code @PartitionKey}),
 * restreint chaque {@code UPDATE} et {@code DELETE} sans entrer dans la clé primaire du modèle Hibernate. L'y ajouter réduirait la
 * jointure des collections d'éléments à la seule colonne {@code id} et ferait échouer la construction du modèle (Hibernate 7.4).
 * Le schéma reste celui de Liquibase ({@code ddl-auto: none}).
 */
public class DialectePostgresql extends PostgreSQLDialect {

    public DialectePostgresql(DialectResolutionInfo info) {
        super(info);
    }

    @Override
    public boolean addPartitionKeyToPrimaryKey() {
        return false;
    }
}
