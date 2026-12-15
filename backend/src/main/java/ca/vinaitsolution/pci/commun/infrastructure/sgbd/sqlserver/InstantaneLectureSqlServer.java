package ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver;

import ca.vinaitsolution.pci.commun.infrastructure.sgbd.InstantaneLecture;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.sql.SQLException;

/**
 * SQL Server : l'instantané est l'isolation {@code SNAPSHOT} (base en {@code ALLOW_SNAPSHOT_ISOLATION ON}, ADR 0067). Son
 * {@code REPEATABLE READ} garderait au contraire un verrou partagé sur chaque ligne lue, bloquant les écritures pendant tout l'export.
 * Spring n'admet que les niveaux standard : le niveau est posé sur la connexion de la transaction avant tout accès aux données (le
 * pool le rétablit au retour de la connexion).
 */
@Component
@ConditionalOnProperty(name = "pci.sgbd.moteur", havingValue = "sqlserver")
public class InstantaneLectureSqlServer implements InstantaneLecture {

    /** {@code SQLServerConnection.TRANSACTION_SNAPSHOT} ; le pilote n'est qu'une dépendance d'exécution. */
    static final int SNAPSHOT = 0x1000;

    private final TransactionTemplate lecture;
    private final DataSource source;

    public InstantaneLectureSqlServer(PlatformTransactionManager transactions, DataSource source) {
        this.lecture = new TransactionTemplate(transactions);
        this.lecture.setReadOnly(true);
        this.source = source;
    }

    @Override
    public void executer(Runnable travail) {
        lecture.executeWithoutResult(etat -> {
            isoler();
            travail.run();
        });
    }

    private void isoler() {
        try {
            DataSourceUtils.getConnection(source).setTransactionIsolation(SNAPSHOT);
        } catch (SQLException erreur) {
            throw new IllegalStateException("Isolation SNAPSHOT refusée par SQL Server", erreur);
        }
    }
}
