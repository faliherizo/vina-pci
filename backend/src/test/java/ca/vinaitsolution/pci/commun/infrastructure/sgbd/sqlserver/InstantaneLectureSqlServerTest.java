package ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver;

import ca.vinaitsolution.pci.commun.infrastructure.sgbd.InstantaneLecture;
import ca.vinaitsolution.pci.commun.infrastructure.sgbd.InstantaneLectureContrat;
import ca.vinaitsolution.pci.notification.application.port.NotificationLecture;
import ca.vinaitsolution.pci.notification.domaine.port.NotificationRepository;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Instantané de lecture sur SQL Server 2022 réel : isolation {@code SNAPSHOT} (base en {@code ALLOW_SNAPSHOT_ISOLATION ON}) ; une base
 * qui la refuse fait échouer la lecture au lieu de la rendre incohérente.
 */
class InstantaneLectureSqlServerTest extends IntegrationSqlServer implements InstantaneLectureContrat {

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
    void doitEchouerSiLaBaseRefuseLIsolationSnapshot() throws SQLException {
        // Arrange
        DataSource source = mock(DataSource.class);
        Connection connexion = mock(Connection.class);
        when(source.getConnection()).thenReturn(connexion);
        doThrow(new SQLException("Snapshot isolation transaction failed")).when(connexion)
                .setTransactionIsolation(InstantaneLectureSqlServer.SNAPSHOT);
        InstantaneLectureSqlServer refusee = new InstantaneLectureSqlServer(mock(PlatformTransactionManager.class), source);

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> refusee.executer(() -> { }));
    }

    @Test
    void doitOuvrirUneTransactionEnLectureSeuleIsoleeEnSnapshot() throws SQLException {
        // Arrange
        PlatformTransactionManager transactions = mock(PlatformTransactionManager.class);
        DataSource source = mock(DataSource.class);
        Connection connexion = mock(Connection.class);
        when(source.getConnection()).thenReturn(connexion);
        ArgumentCaptor<TransactionDefinition> definition = ArgumentCaptor.forClass(TransactionDefinition.class);

        // Act
        new InstantaneLectureSqlServer(transactions, source).executer(() -> { });

        // Assert
        verify(transactions).getTransaction(definition.capture());
        assertThat(definition.getValue().isReadOnly()).isTrue();
        verify(connexion).setTransactionIsolation(InstantaneLectureSqlServer.SNAPSHOT);
    }
}
