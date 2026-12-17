package ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver;

import org.hibernate.dialect.SQLServerDialect;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolutionInfo;

/**
 * Dialecte SQL Server de la plateforme (ADR 0068) : la colonne du tenant, clé de partition des entités ({@code @PartitionKey}),
 * restreint chaque {@code UPDATE} et {@code DELETE} — sans elle, SQL Server balaie l'index cluster {@code (locataire_id, id)} et
 * verrouille toutes les lignes lues, d'où des interblocages entre mises à jour de lignes distinctes. Elle n'entre pas dans la clé
 * primaire du modèle Hibernate, ce qui réduirait la jointure des collections d'éléments à la seule colonne {@code id}.
 */
public class DialecteSqlServer extends SQLServerDialect {

    public DialecteSqlServer(DialectResolutionInfo info) {
        super(info);
    }

    @Override
    public boolean addPartitionKeyToPrimaryKey() {
        return false;
    }
}
