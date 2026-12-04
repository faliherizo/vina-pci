package ca.vinaitsolution.pci.commun.infrastructure.sgbd.postgresql;

import ca.vinaitsolution.pci.commun.infrastructure.locataire.ContexteSession;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.ContexteSessionContrat;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.VariableSession;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Map;

/** Contrat de {@link ContexteSession} contre PostgreSQL réel, avec le rôle applicatif soumis à la RLS. */
class ContexteSessionPostgresqlTest extends IntegrationPostgres implements ContexteSessionContrat {

    private static final Map<VariableSession, String> NOMS = Map.of(
            VariableSession.LOCATAIRE, "app.locataire_id",
            VariableSession.PORTEE, "app.portee");

    @Autowired
    private ContexteSession session;

    @Autowired
    private TransactionTemplate transaction;

    @Autowired
    private JdbcClient jdbc;

    @Override
    public ContexteSession session() {
        return session;
    }

    @Override
    public TransactionTemplate transaction() {
        return transaction;
    }

    @Override
    public String lire(VariableSession variable) {
        return jdbc.sql("SELECT current_setting(:nom, true)").param("nom", NOMS.get(variable)).query(String.class).single();
    }
}
