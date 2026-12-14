package ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver;

import org.springframework.jdbc.datasource.DelegatingDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Source de données qui efface les clés {@code app.locataire_id} et {@code app.portee} du contexte de session SQL Server sur chaque
 * connexion empruntée (voir {@link ContexteEffaceALEmprunt}). Un effacement en échec rend la connexion et propage l'erreur : aucune
 * requête ne s'exécute avec un contexte incertain (échec fermé).
 */
public final class SourceEffacantLeContexte extends DelegatingDataSource {

    public SourceEffacantLeContexte(DataSource cible) {
        super(cible);
    }

    @Override
    public Connection getConnection() throws SQLException {
        return effacer(super.getConnection());
    }

    @Override
    public Connection getConnection(String utilisateur, String motDePasse) throws SQLException {
        return effacer(super.getConnection(utilisateur, motDePasse));
    }

    private static Connection effacer(Connection connexion) throws SQLException {
        try (Statement instruction = connexion.createStatement()) {
            instruction.execute(ContexteSessionSqlServer.EFFACER);
            return connexion;
        } catch (SQLException e) {
            connexion.close();
            throw e;
        }
    }
}
