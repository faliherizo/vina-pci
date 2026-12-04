package ca.vinaitsolution.pci.commun.infrastructure.sgbd.postgresql;

import ca.vinaitsolution.pci.commun.infrastructure.locataire.ContexteSession;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.VariableSession;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Variables de session PostgreSQL : {@code set_config(..., true)} les limite à la transaction, rien ne fuit vers la requête suivante
 * qui réutilise la connexion. Les noms sont ceux que lisent les politiques RLS ({@code current_setting}).
 */
@Component
@ConditionalOnProperty(name = "pci.sgbd.moteur", havingValue = "postgresql", matchIfMissing = true)
public class ContexteSessionPostgresql implements ContexteSession {

    private static final Map<VariableSession, String> NOMS = Map.of(
            VariableSession.LOCATAIRE, "app.locataire_id",
            VariableSession.PORTEE, "app.portee");

    private final JdbcClient jdbc;

    public ContexteSessionPostgresql(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void declarer(VariableSession variable, String valeur) {
        jdbc.sql("SELECT set_config(:nom, :valeur, true)")
                .param("nom", NOMS.get(variable))
                .param("valeur", valeur)
                .query().singleRow();
    }
}
