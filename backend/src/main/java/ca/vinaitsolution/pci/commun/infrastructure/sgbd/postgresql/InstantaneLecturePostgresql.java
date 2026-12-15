package ca.vinaitsolution.pci.commun.infrastructure.sgbd.postgresql;

import ca.vinaitsolution.pci.commun.infrastructure.sgbd.InstantaneLecture;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/** PostgreSQL : {@code REPEATABLE READ} est un instantané (MVCC) pris au premier accès, sans verrou de lecture. */
@Component
@ConditionalOnProperty(name = "pci.sgbd.moteur", havingValue = "postgresql", matchIfMissing = true)
public class InstantaneLecturePostgresql implements InstantaneLecture {

    private final TransactionTemplate instantane;

    public InstantaneLecturePostgresql(PlatformTransactionManager transactions) {
        this.instantane = new TransactionTemplate(transactions);
        this.instantane.setReadOnly(true);
        this.instantane.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);
    }

    @Override
    public void executer(Runnable travail) {
        instantane.executeWithoutResult(etat -> travail.run());
    }
}
