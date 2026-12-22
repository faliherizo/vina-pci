package ca.vinaitsolution.pci.commun.infrastructure.sgbd.postgresql;

import ca.vinaitsolution.pci.commun.infrastructure.sgbd.InstantaneLecture;
import ca.vinaitsolution.pci.commun.infrastructure.sgbd.InstantaneLectureContrat;
import ca.vinaitsolution.pci.notification.application.port.NotificationLecture;
import ca.vinaitsolution.pci.notification.domaine.port.NotificationRepository;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/** Instantané de lecture sur PostgreSQL réel : {@code REPEATABLE READ} (MVCC). */
class InstantaneLecturePostgresqlTest extends IntegrationPostgres implements InstantaneLectureContrat {

    @Autowired
    private InstantaneLecture instantane;

    @Autowired
    private NotificationRepository notifications;

    @Autowired
    private NotificationLecture lecture;

    @Override
    public InstantaneLecture instantane() {
        return instantane;
    }

    @Override
    public NotificationRepository notifications() {
        return notifications;
    }

    @Override
    public NotificationLecture lecture() {
        return lecture;
    }

    @Test
    void doitOuvrirUneTransactionEnLectureSeuleEtLectureRepetable() {
        // Arrange
        PlatformTransactionManager transactions = mock(PlatformTransactionManager.class);
        ArgumentCaptor<TransactionDefinition> definition = ArgumentCaptor.forClass(TransactionDefinition.class);

        // Act
        new InstantaneLecturePostgresql(transactions).executer(() -> { });

        // Assert
        verify(transactions).getTransaction(definition.capture());
        assertThat(definition.getValue().isReadOnly()).isTrue();
        assertThat(definition.getValue().getIsolationLevel()).isEqualTo(TransactionDefinition.ISOLATION_REPEATABLE_READ);
    }
}
