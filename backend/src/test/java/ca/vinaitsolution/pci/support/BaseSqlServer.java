package ca.vinaitsolution.pci.support;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import liquibase.Scope;
import liquibase.changelog.ChangeLogParameters;
import liquibase.command.CommandScope;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import org.testcontainers.mssqlserver.MSSQLServerContainer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * SQL Server 2022 réel, préparé comme en production (ST-70 b, ADR 0067) : {@code docker/sqlserver/initialisation.sql} crée la base et
 * les deux connexions, puis Liquibase applique le changelog SQL Server avec {@code pci_proprietaire}. Les essais lisent et écrivent
 * avec {@code pci_application}, soumis aux politiques de sécurité. Un seul conteneur pour toute la construction, démarré au premier
 * usage.
 */
public final class BaseSqlServer {

    /** Même image que le service « sqlserver » de docker-compose.yml, épinglée par empreinte (SQL Server 2022, 16.0.4315.2). */
    public static final String IMAGE_PAR_DEFAUT =
            "mcr.microsoft.com/mssql/server@sha256:11927f5edc5122658e90b3a80ee36e8aef779310bf771415c1d89271859c73fd";
    /**
     * Image retenue : la propriété {@code pci.essais.sqlserver.image} en substitue une autre pour qualifier une version plus récente du
     * moteur avec les mêmes essais (B.6.2 de l'appel d'offres SQO-2627-034-L : SGBD de moins de deux ans, soit SQL Server 2025).
     */
    public static final String IMAGE = imageRetenue(System.getProperty("pci.essais.sqlserver.image"));
    public static final String CHANGELOG = "db/sqlserver/db.changelog-master.yaml";
    public static final String APPLICATION = "pci_application";
    public static final String PROPRIETAIRE = "pci_proprietaire";
    private static final String MOT_DE_PASSE_APPLICATION = "Application-Essai-2026!";
    private static final String MOT_DE_PASSE_PROPRIETAIRE = "Proprietaire-Essai-2026!";
    private static final Path INITIALISATION = Path.of("..", "docker", "sqlserver", "initialisation.sql");
    // Même contexte que le profil test sur PostgreSQL : les données de démonstration n'entrent pas dans la base des essais.
    private static final String CONTEXTE_ESSAIS = "test";
    private static final String CONTEXTE_DEMONSTRATION = "demo";
    private static final int CHANGESETS_DEMONSTRATION = 6;
    private static final Pattern LOT = Pattern.compile("(?m)^GO\\s*$");

    private static MSSQLServerContainer conteneur;
    private static HikariDataSource application;
    private static HikariDataSource proprietaire;

    private BaseSqlServer() {
    }

    /** Pool de {@code pci_application} (deux connexions), base migrée. */
    public static synchronized HikariDataSource application() {
        preparer();
        return application;
    }

    /** Pool de {@code pci_proprietaire} (membre de db_owner) : préparer des données hors de l'API ou inspecter le catalogue. */
    public static synchronized HikariDataSource proprietaire() {
        preparer();
        return proprietaire;
    }

    /** Pool distinct de {@code pci_application}, de la taille voulue : observer la reprise d'une même connexion. */
    public static synchronized HikariDataSource nouveauPoolApplication(int taille) {
        preparer();
        return pool(APPLICATION, MOT_DE_PASSE_APPLICATION, taille);
    }

    /** Mot de passe de {@code pci_application} dans le conteneur d'essai (valeur de test, publique par nature). */
    public static String motDePasseApplication() {
        return MOT_DE_PASSE_APPLICATION;
    }

    /** Adresse JDBC de la base {@code pci}. */
    public static synchronized String url() {
        preparer();
        return urlBase();
    }

    static String imageRetenue(String substitut) {
        return substitut == null || substitut.isBlank() ? IMAGE_PAR_DEFAUT : substitut.strip();
    }

    private static void preparer() {
        if (conteneur != null) {
            return;
        }
        MSSQLServerContainer sqlServer = new MSSQLServerContainer(IMAGE).acceptLicense()
                // Sur un poste chargé (vérification complète en parallèle), le moteur met plus que les 240 s par défaut à accepter les connexions.
                .withStartupTimeoutSeconds(360);
        sqlServer.start();
        conteneur = sqlServer;
        initialiser();
        proprietaire = pool(PROPRIETAIRE, MOT_DE_PASSE_PROPRIETAIRE, 2);
        migrer();
        application = pool(APPLICATION, MOT_DE_PASSE_APPLICATION, 2);
    }

    private static void initialiser() {
        Map<String, String> variables = Map.of(
                "$(PCI_DB_PROPRIETAIRE_MOT_DE_PASSE)", MOT_DE_PASSE_PROPRIETAIRE,
                "$(PCI_DB_MOT_DE_PASSE)", MOT_DE_PASSE_APPLICATION);
        try (Connection connexion = DriverManager.getConnection(conteneur.getJdbcUrl(), conteneur.getUsername(),
                conteneur.getPassword()); Statement instruction = connexion.createStatement()) {
            String script = Files.readString(INITIALISATION);
            for (Map.Entry<String, String> variable : variables.entrySet()) {
                script = script.replace(variable.getKey(), variable.getValue());
            }
            for (String lot : LOT.split(script)) {
                if (!lot.isBlank()) {
                    instruction.execute(lot);
                }
            }
        } catch (IOException | SQLException e) {
            throw new IllegalStateException("Initialisation de SQL Server impossible", e);
        }
    }

    private static void migrer() {
        executer("update", Map.of(), CONTEXTE_ESSAIS);
    }

    /**
     * Applique les données fictives de démonstration du socle (contexte {@code demo}, ST-70 c) sur la base déjà migrée : ce que fait
     * le profil local sur SQL Server. À annuler par {@link #annulerDemonstration()}, la base étant partagée par toute la construction.
     */
    public static synchronized void appliquerDemonstration() {
        preparer();
        executer("update", Map.of(), CONTEXTE_DEMONSTRATION);
    }

    /** Annule les changesets de démonstration, les derniers appliqués, par leurs instructions {@code --rollback}. */
    public static synchronized void annulerDemonstration() {
        preparer();
        executer("rollbackCount", Map.of("count", CHANGESETS_DEMONSTRATION), CONTEXTE_DEMONSTRATION);
    }

    private static void executer(String commande, Map<String, Object> arguments, String contextes) {
        try (Connection connexion = proprietaire.getConnection()) {
            Database base = DatabaseFactory.getInstance().findCorrectDatabaseImplementation(new JdbcConnection(connexion));
            ChangeLogParameters parametres = new ChangeLogParameters(base);
            parametres.set("role_application", APPLICATION);
            CommandScope etape = new CommandScope(commande);
            arguments.forEach(etape::addArgumentValue);
            Scope.child(Map.of(), () -> etape
                    .addArgumentValue("database", base)
                    .addArgumentValue("changelogFile", CHANGELOG)
                    .addArgumentValue("changelogParameters", parametres)
                    .addArgumentValue("contexts", contextes)
                    .execute());
        } catch (Exception e) {
            throw new IllegalStateException("Migration Liquibase de SQL Server impossible", e);
        }
    }

    private static HikariDataSource pool(String utilisateur, String motDePasse, int taille) {
        HikariConfig configuration = new HikariConfig();
        configuration.setJdbcUrl(urlBase());
        configuration.setUsername(utilisateur);
        configuration.setPassword(motDePasse);
        configuration.setMaximumPoolSize(taille);
        return new HikariDataSource(configuration);
    }

    private static String urlBase() {
        return conteneur.getJdbcUrl() + ";databaseName=pci";
    }
}
