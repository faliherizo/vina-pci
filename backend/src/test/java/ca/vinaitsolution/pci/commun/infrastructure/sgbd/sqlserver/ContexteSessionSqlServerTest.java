package ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver;

import ca.vinaitsolution.pci.commun.infrastructure.locataire.ContexteSession;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.ContexteSessionContrat;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.VariableSession;
import ca.vinaitsolution.pci.support.BaseSqlServer;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.core.simple.JdbcClient.StatementSpec;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Contrat de {@link ContexteSession} contre SQL Server 2022 réel (ADR 0063), à travers de vrais pools Hikari. Le contrat tourne sur un
 * pool d'<strong>une</strong> connexion, reprise d'une transaction à l'autre : c'est là qu'un contexte oublié fuirait d'un tenant à
 * l'autre. Un pool de deux connexions sert aux transactions imbriquées et à la propagation sans transaction réelle ; on y lit alors
 * le contexte de chaque connexion du pool.
 */
@Tag(IntegrationPostgres.ETIQUETTE)
class ContexteSessionSqlServerTest implements ContexteSessionContrat {

    private static final Map<VariableSession, String> CLES = Map.of(
            VariableSession.LOCATAIRE, "app.locataire_id",
            VariableSession.PORTEE, "app.portee");
    private static final String LIRE = "SELECT CAST(SESSION_CONTEXT(N'app.locataire_id') AS NVARCHAR(64))";

    private static final HikariDataSource UNE_CONNEXION = pool(1);
    private static final JdbcClient JDBC = JdbcClient.create(UNE_CONNEXION);
    private static final TransactionTemplate TRANSACTION = new TransactionTemplate(new DataSourceTransactionManager(UNE_CONNEXION));
    private static final HikariDataSource DEUX_CONNEXIONS = pool(2);
    private static final DataSourceTransactionManager GESTIONNAIRE_DEUX = new DataSourceTransactionManager(DEUX_CONNEXIONS);

    private final ContexteSession session = new ContexteSessionSqlServer(JDBC);
    private final ContexteSession sessionDeux = new ContexteSessionSqlServer(JdbcClient.create(DEUX_CONNEXIONS));

    @Override
    public ContexteSession session() {
        return session;
    }

    @Override
    public TransactionTemplate transaction() {
        return TRANSACTION;
    }

    @Override
    public String lire(VariableSession variable) {
        return JDBC.sql("SELECT CAST(SESSION_CONTEXT(:cle) AS NVARCHAR(64))").param("cle", CLES.get(variable))
                .query(String.class).optional().orElse(null);
    }

    @Test
    void doitOublierLaVariableApresUneAnnulation() {
        // Arrange
        String locataire = UUID.randomUUID().toString();
        TRANSACTION.executeWithoutResult(statut -> {
            session.declarer(VariableSession.LOCATAIRE, locataire);
            statut.setRollbackOnly();
        });

        // Act
        String lue = TRANSACTION.execute(statut -> lire(VariableSession.LOCATAIRE));

        // Assert
        assertThat(lue).isNull();
    }

    @Test
    void doitOublierLaVariableApresUneTransactionCondamneeParUneErreurSql() {
        // Arrange
        String locataire = UUID.randomUUID().toString();
        transactionCondamnee(locataire);

        // Act
        String lue = TRANSACTION.execute(statut -> lire(VariableSession.LOCATAIRE));

        // Assert
        assertThat(lue).isNull();
    }

    @Test
    void doitOublierLaVariableApresPlusieursDeclarationsDansLaMemeTransaction() {
        // Arrange
        TRANSACTION.executeWithoutResult(statut -> {
            session.declarer(VariableSession.LOCATAIRE, UUID.randomUUID().toString());
            session.declarer(VariableSession.PORTEE, "plateforme");
            session.declarer(VariableSession.LOCATAIRE, UUID.randomUUID().toString());
        });

        // Act
        List<String> lues = TRANSACTION.execute(statut -> List.of(String.valueOf(lire(VariableSession.LOCATAIRE)),
                String.valueOf(lire(VariableSession.PORTEE))));

        // Assert
        assertThat(lues).containsOnly("null");
    }

    @Test
    void doitEffacerLaConnexionDeChaqueTransactionImbriquee() {
        // Arrange
        TransactionTemplate externe = new TransactionTemplate(GESTIONNAIRE_DEUX);
        TransactionTemplate interne = new TransactionTemplate(GESTIONNAIRE_DEUX);
        interne.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        externe.executeWithoutResult(statut -> {
            sessionDeux.declarer(VariableSession.LOCATAIRE, UUID.randomUUID().toString());
            interne.executeWithoutResult(imbrique -> sessionDeux.declarer(VariableSession.LOCATAIRE, UUID.randomUUID().toString()));
        });

        // Act
        List<String> contextes = contextesDesDeuxConnexions();

        // Assert
        assertThat(contextes).hasSize(2).containsOnlyNulls();
    }

    @Test
    void doitRefuserUneDeclarationSansTransactionReelle() {
        // Arrange
        TransactionTemplate sansTransaction = new TransactionTemplate(GESTIONNAIRE_DEUX);
        sansTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_SUPPORTS);
        String locataire = UUID.randomUUID().toString();

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> sansTransaction.executeWithoutResult(
                statut -> sessionDeux.declarer(VariableSession.LOCATAIRE, locataire))).withMessageContaining("hors transaction");
    }

    @Test
    void doitRefuserUneDeclarationHorsTransaction() {
        // Arrange
        String locataire = UUID.randomUUID().toString();

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> session.declarer(VariableSession.LOCATAIRE, locataire))
                .withMessageContaining("hors transaction");
    }

    @Test
    void doitFaireEchouerLaValidationSiLEffacementEchoue() {
        // Arrange
        ContexteSession effacementEnEchec = new ContexteSessionSqlServer(effacementInterbloque());
        String locataire = UUID.randomUUID().toString();

        // Act
        Throwable erreur = catchThrowable(() -> TRANSACTION.executeWithoutResult(
                statut -> effacementEnEchec.declarer(VariableSession.LOCATAIRE, locataire)));

        // Assert
        assertThat(erreur).isInstanceOf(CannotAcquireLockException.class);
    }

    /**
     * Client JDBC dont l'effacement est choisi comme victime d'un interblocage (ST-77) : la validation doit échouer, jamais passer pour
     * réussie alors que le moteur a annulé la transaction.
     */
    private static JdbcClient effacementInterbloque() {
        StatementSpec enEchec = (StatementSpec) Proxy.newProxyInstance(StatementSpec.class.getClassLoader(),
                new Class<?>[] {StatementSpec.class}, (proxy, methode, arguments) -> {
                    throw new CannotAcquireLockException("victime d'interblocage");
                });
        return (JdbcClient) Proxy.newProxyInstance(JdbcClient.class.getClassLoader(), new Class<?>[] {JdbcClient.class},
                (proxy, methode, arguments) -> ContexteSessionSqlServer.EFFACER.equals(arguments[0]) ? enEchec
                        : methode.invoke(JDBC, arguments));
    }

    /** Déclare le tenant puis provoque une erreur sous XACT_ABORT : SQL Server condamne la transaction, Spring l'annule. */
    private void transactionCondamnee(String locataire) {
        try {
            TRANSACTION.executeWithoutResult(statut -> {
                session.declarer(VariableSession.LOCATAIRE, locataire);
                JDBC.sql("SET XACT_ABORT ON; SELECT 1 / 0").query().singleRow();
            });
        } catch (DataAccessException attendue) {
            JDBC.sql("SET XACT_ABORT OFF").update();
        }
    }

    /** Emprunte en même temps les deux connexions du pool et lit le tenant de chacune. */
    private static List<String> contextesDesDeuxConnexions() {
        try (Connection premiere = DEUX_CONNEXIONS.getConnection(); Connection seconde = DEUX_CONNEXIONS.getConnection()) {
            List<String> contextes = new ArrayList<>();
            for (Connection connexion : List.of(premiere, seconde)) {
                try (Statement requete = connexion.createStatement(); ResultSet resultat = requete.executeQuery(LIRE)) {
                    resultat.next();
                    contextes.add(resultat.getString(1));
                }
            }
            return contextes;
        } catch (SQLException erreur) {
            throw new IllegalStateException(erreur);
        }
    }

    private static HikariDataSource pool(int taille) {
        return BaseSqlServer.nouveauPoolApplication(taille);
    }
}
