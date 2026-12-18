package ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver;

import ca.vinaitsolution.pci.commun.infrastructure.locataire.VariableSession;
import ca.vinaitsolution.pci.support.BaseSqlServer;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Données fictives de démonstration du socle sur SQL Server (ST-70 c) : les changesets du contexte {@code demo} s'appliquent par
 * Liquibase sur le schéma réel, restent soumis aux politiques de sécurité (lues avec {@code pci_application} et le contexte du
 * tenant), et leurs instructions d'annulation les retirent. La base étant partagée par toute la construction, la dernière méthode
 * annule ce que la classe a appliqué.
 */
@Tag(IntegrationPostgres.ETIQUETTE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DonneesDemonstrationSqlServerTest {

    private static final UUID DEMONSTRATION = UUID.fromString("0f3c2b1a-0000-4000-8000-00000000d3a0");
    private static final UUID BOUT_EN_BOUT = UUID.fromString("0f3c2b1a-0000-4000-8000-00000000e2e9");
    private static final JdbcClient APPLICATION = JdbcClient.create(BaseSqlServer.application());
    private static final TransactionTemplate TRANSACTION =
            new TransactionTemplate(new DataSourceTransactionManager(BaseSqlServer.application()));
    private static final ContexteSessionSqlServer SESSION = new ContexteSessionSqlServer(APPLICATION);

    @BeforeAll
    static void appliquer() {
        BaseSqlServer.appliquerDemonstration();
    }

    @Test
    @Order(1)
    void doitInscrireLesDeuxTenantsDeDemonstrationAuRegistre() {
        // Arrange
        String requete = "SELECT code FROM locataire.locataire WHERE locataire_id IN (:demo, :e2e) ORDER BY code";

        // Act
        List<String> codes = enPlateforme(jdbc -> jdbc.sql(requete)
                .param("demo", DEMONSTRATION).param("e2e", BOUT_EN_BOUT).query(String.class).list());

        // Assert
        assertThat(codes).hasSize(2).contains("demo");
    }

    @Test
    @Order(2)
    void doitLireLesInstallationsDuTenantDeDemonstrationAvecLeursAccents() {
        // Arrange
        String requete = "SELECT nom FROM organisation.installation ORDER BY code";

        // Act
        List<String> noms = enTenant(DEMONSTRATION, jdbc -> jdbc.sql(requete).query(String.class).list());

        // Assert
        assertThat(noms).containsExactly("Centre d'hébergement de démonstration", "Hôpital de démonstration");
    }

    @Test
    @Order(3)
    void doitDonnerAuTenantDeDemonstrationSesProfilsEtSesCatalogues() {
        // Arrange
        String requete = """
                SELECT (SELECT COUNT(*) FROM identite.utilisateur) + 100 * (SELECT COUNT(*) FROM referentiel.catalogue)
                """;

        // Act
        Integer compte = enTenant(DEMONSTRATION, jdbc -> jdbc.sql(requete).query(Integer.class).single());

        // Assert
        assertThat(compte).isEqualTo(11 + 100 * 8);
    }

    @Test
    @Order(4)
    void doitIsolerLesDonneesDuTenantDeDemonstrationDuTenantDeBoutEnBout() {
        // Arrange
        String requete = "SELECT COUNT(*) FROM organisation.installation";

        // Act
        Integer visibles = enTenant(BOUT_EN_BOUT, jdbc -> jdbc.sql(requete).query(Integer.class).single());

        // Assert
        assertThat(visibles).isZero();
    }

    @Test
    @Order(5)
    void doitDonnerAuxDeuxTenantsLeComplementDAideDuRegistreDesCas() {
        // Arrange
        String requete = "SELECT JSON_VALUE(blocs, '$.\"fr-CA\"[0].texte') FROM configuration.complement_aide WHERE cle_ecran = 'cas'";

        // Act
        List<String> textes = enTenant(BOUT_EN_BOUT, jdbc -> jdbc.sql(requete).query(String.class).list());

        // Assert
        assertThat(textes).containsExactly("Joindre l'équipe PCI au poste 1234 avant de confirmer un cas de C. difficile.");
    }

    @Test
    @Order(6)
    void doitRetirerToutesLesDonneesDeDemonstrationALAnnulation() {
        // Arrange
        String requete = """
                SELECT (SELECT COUNT(*) FROM identite.permission_role) + (SELECT COUNT(*) FROM referentiel.valeur_catalogue)
                     + (SELECT COUNT(*) FROM organisation.installation) + (SELECT COUNT(*) FROM locataire.locataire)
                     + (SELECT COUNT(*) FROM configuration.complement_aide)
                """;

        // Act
        BaseSqlServer.annulerDemonstration();

        // Assert
        Integer restantes = enTenant(DEMONSTRATION, jdbc -> jdbc.sql(requete).query(Integer.class).single());
        assertThat(restantes).isZero();
    }

    private static <T> T enTenant(UUID locataire, Function<JdbcClient, T> action) {
        return TRANSACTION.execute(statut -> {
            SESSION.declarer(VariableSession.LOCATAIRE, locataire.toString());
            return action.apply(APPLICATION);
        });
    }

    private static <T> T enPlateforme(Function<JdbcClient, T> action) {
        return TRANSACTION.execute(statut -> {
            SESSION.declarer(VariableSession.PORTEE, "plateforme");
            return action.apply(APPLICATION);
        });
    }
}
