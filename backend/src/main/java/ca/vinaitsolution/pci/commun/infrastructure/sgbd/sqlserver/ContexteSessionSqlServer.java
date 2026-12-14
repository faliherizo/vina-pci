package ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver;

import ca.vinaitsolution.pci.commun.infrastructure.locataire.ContexteSession;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.VariableSession;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Map;

/**
 * Contexte de session SQL Server ({@code sp_set_session_context}), lu par les prédicats de sécurité ({@code SESSION_CONTEXT}) ;
 * ADR 0063. Contrairement à {@code set_config(..., true)} de PostgreSQL, le contexte vit autant que la <em>connexion</em> : rendue
 * au pool, elle le garderait pour la requête suivante, peut-être d'un autre tenant. La valeur est donc effacée avant la fin de la
 * transaction (validation comme annulation), et déclarer hors transaction est refusé.
 */
@Component
@ConditionalOnProperty(name = "pci.sgbd.moteur", havingValue = "sqlserver")
public class ContexteSessionSqlServer implements ContexteSession {

    private static final Map<VariableSession, String> CLES = Map.of(
            VariableSession.LOCATAIRE, "app.locataire_id",
            VariableSession.PORTEE, "app.portee");

    private final JdbcClient jdbc;

    public ContexteSessionSqlServer(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void declarer(VariableSession variable, String valeur) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException("Contexte de session SQL Server déclaré hors transaction : il survivrait à la requête");
        }
        String cle = CLES.get(variable);
        jdbc.sql("EXEC sp_set_session_context @key = :cle, @value = :valeur").param("cle", cle).param("valeur", valeur).update();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void beforeCompletion() {
                jdbc.sql("EXEC sp_set_session_context @key = :cle, @value = NULL").param("cle", cle).update();
            }
        });
    }
}
