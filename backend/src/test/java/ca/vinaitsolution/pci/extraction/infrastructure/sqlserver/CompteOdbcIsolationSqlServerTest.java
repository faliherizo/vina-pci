package ca.vinaitsolution.pci.extraction.infrastructure.sqlserver;

import ca.vinaitsolution.pci.support.BaseSqlServer;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * ST-70 d (ST-74 CA-3, ADR 0064) sur SQL Server réel : un compte ODBC, utilisateur contenu membre de {@code pci_odbc}, ne lit que les
 * vues du schéma {@code rapports}, et seulement les rangées du tenant de son compte ; toute écriture, toute lecture d'une table et tout
 * changement de tenant par la session sont refusés. Le mode ENTRA se rattache une identité Entra ID, que seul Azure SQL connaît.
 */
class CompteOdbcIsolationSqlServerTest extends IntegrationSqlServer {

    @Test
    void doitNeMontrerAuCompteQueLesSejoursDeSonTenant() {
        // Arrange
        UUID tenant = UUID.randomUUID();
        UUID voisin = UUID.randomUUID();
        UUID sejour = creerSejour(tenant, UUID.randomUUID());
        creerSejour(voisin, UUID.randomUUID());
        String compte = creerCompte(tenant);
        creerCompte(voisin);

        // Act
        List<UUID> vus = odbc(compte).sql("SELECT sejour_id FROM rapports.sejours").query(UUID.class).list();

        // Assert
        assertThat(vus).containsExactly(sejour);
    }

    @Test
    void doitIgnorerUnTenantPositionneParLaSessionOdbc() {
        // Arrange
        UUID voisin = UUID.randomUUID();
        creerSejour(voisin, UUID.randomUUID());
        creerCompte(voisin);
        JdbcClient session = odbc(creerCompte(UUID.randomUUID()));
        session.sql("EXEC sp_set_session_context @key = N'app.locataire_id', @value = :t").param("t", voisin.toString()).update();

        // Act
        Long vus = session.sql("SELECT COUNT_BIG(*) FROM rapports.sejours").query(Long.class).single();

        // Assert
        assertThat(vus).isZero();
    }

    @Test
    void doitRefuserAuCompteLaLectureDUneTable() {
        // Arrange
        JdbcClient session = odbc(creerCompte(UUID.randomUUID()));

        // Act & Assert
        assertThatThrownBy(() -> session.sql("SELECT COUNT_BIG(*) FROM parcours.sejour").query(Long.class).single())
                .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("permission was denied");
    }

    @Test
    void doitRefuserAuCompteLaLectureDuSel() {
        // Arrange
        JdbcClient session = odbc(creerCompte(UUID.randomUUID()));

        // Act & Assert
        assertThatThrownBy(() -> session.sql("SELECT COUNT_BIG(*) FROM rapports_interne.sel_locataire").query(Long.class).single())
                .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("permission was denied");
    }

    @Test
    void doitRefuserAuCompteTouteEcriture() {
        // Arrange
        JdbcClient session = odbc(creerCompte(UUID.randomUUID()));

        // Act & Assert
        assertThatThrownBy(() -> session.sql("DELETE FROM parcours.sejour").update())
                .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("permission was denied");
    }

    @Test
    void doitRefuserAuCompteDeCreerUnAutreCompte() {
        // Arrange
        JdbcClient session = odbc(creerCompte(UUID.randomUUID()));

        // Act & Assert
        assertThatThrownBy(() -> session.sql("EXEC rapports_interne.creer_compte :n, 'x', 'x', :m").param("n", nouveauNom())
                .param("m", motDePasse("x")).update())
                .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("permission was denied");
    }

    @Test
    void doitPseudonymiserLUsagerParLeSelDuTenantSansExposerSonIdentifiant() {
        // Arrange
        UUID tenant = UUID.randomUUID();
        UUID usager = UUID.randomUUID();
        creerSejour(tenant, usager);
        creerSejour(tenant, usager);
        String compte = creerCompte(tenant);
        byte[] sel = enTenant(tenant, jdbc -> jdbc.sql("SELECT sel FROM rapports_interne.sel_locataire").query(byte[].class).single());

        // Act
        List<String> pseudonymes = odbc(compte).sql("SELECT usager FROM rapports.sejours").query(String.class).list();

        // Assert
        assertThat(pseudonymes).containsExactly(sha256(sel, usager), sha256(sel, usager));
    }

    @Test
    void doitDonnerAuMemeUsagerUnPseudonymeDifferentDansChaqueTenant() {
        // Arrange
        UUID usager = UUID.randomUUID();
        UUID tenant = UUID.randomUUID();
        UUID voisin = UUID.randomUUID();
        creerSejour(tenant, usager);
        creerSejour(voisin, usager);
        String compte = creerCompte(tenant);
        String pseudonyme = odbc(creerCompte(voisin)).sql("SELECT usager FROM rapports.sejours").query(String.class).single();

        // Act
        String autre = odbc(compte).sql("SELECT usager FROM rapports.sejours").query(String.class).single();

        // Assert
        assertThat(autre).isNotEqualTo(pseudonyme);
    }

    @Test
    void doitRefuserLaConnexionDUnCompteRevoque() {
        // Arrange
        UUID tenant = UUID.randomUUID();
        String compte = creerCompte(tenant);
        application(tenant).sql("EXEC rapports_interne.revoquer_compte :n").param("n", compte).update();

        // Act
        Throwable erreur = catchThrowable(() -> odbc(compte).sql("SELECT 1").query(Integer.class).single());

        // Assert
        assertThat(erreur).isInstanceOf(DataAccessException.class);
        assertThat(utilisateurs(compte)).isZero();
    }

    @Test
    void doitRemplacerLeMotDePasseAuRenouvellement() {
        // Arrange
        UUID tenant = UUID.randomUUID();
        String compte = creerCompte(tenant);
        application(tenant).sql("EXEC rapports_interne.renouveler_compte :n, :m").param("n", compte)
                .param("m", motDePasse("Nouveau-" + compte)).update();

        // Act
        Integer un = connexion(compte, motDePasse("Nouveau-" + compte)).sql("SELECT 1").query(Integer.class).single();

        // Assert
        assertThat(un).isEqualTo(1);
    }

    @Test
    void doitRefuserLAncienMotDePasseApresRenouvellement() {
        // Arrange
        UUID tenant = UUID.randomUUID();
        String compte = creerCompte(tenant);
        application(tenant).sql("EXEC rapports_interne.renouveler_compte :n, :m").param("n", compte)
                .param("m", motDePasse("Nouveau-" + compte)).update();

        // Act & Assert
        assertThatThrownBy(() -> odbc(compte).sql("SELECT 1").query(Integer.class).single()).isInstanceOf(DataAccessException.class);
    }

    @Test
    void doitRefuserDeRevoquerLeCompteDUnAutreTenant() {
        // Arrange
        String compte = creerCompte(UUID.randomUUID());

        // Act & Assert
        assertThatThrownBy(() -> application(UUID.randomUUID()).sql("EXEC rapports_interne.revoquer_compte :n").param("n", compte)
                .update()).isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("introuvable");
    }

    @Test
    void doitRefuserUnCompteSansTenantDeSession() {
        // Arrange
        JdbcClient application = JdbcClient.create(new DriverManagerDataSource(BaseSqlServer.url(), BaseSqlServer.APPLICATION,
                BaseSqlServer.motDePasseApplication()));

        // Act & Assert
        assertThatThrownBy(() -> application.sql("EXEC rapports_interne.creer_compte :n, 'x', 'x', :m").param("n", nouveauNom())
                .param("m", motDePasse("x")).update())
                .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("tenant de la session absent");
    }

    @Test
    void doitRefuserUnMotDePasseHorsDuFormatGenere() {
        // Arrange
        JdbcClient application = application(UUID.randomUUID());

        // Act & Assert
        assertThatThrownBy(() -> application.sql("EXEC rapports_interne.creer_compte :n, 'x', 'x', 'court'").param("n", nouveauNom())
                .update()).isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("mot de passe de compte ODBC invalide");
    }

    @Test
    void doitRefuserUnNomDUtilisateurHorsDuMotif() {
        // Arrange
        JdbcClient application = application(UUID.randomUUID());

        // Act & Assert
        assertThatThrownBy(() -> application.sql("EXEC rapports_interne.creer_compte 'pci_application', 'x', 'x', :m")
                .param("m", motDePasse("x")).update())
                .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("nom de compte ODBC invalide");
    }

    @Test
    void doitRefuserDeRenouvelerUnCompteEntra() {
        // Arrange
        UUID tenant = UUID.randomUUID();
        String identite = "analyste." + nouveauNom() + "@exemple.ca";
        enTenant(tenant, jdbc -> jdbc.sql("INSERT INTO rapports_interne.compte_odbc (locataire_id, nom_role, libelle, cree_par, cree_le, "
                + "mode) VALUES (:t, :n, 'Power BI', 'pilote', SYSDATETIMEOFFSET(), 'ENTRA')").param("t", tenant).param("n", identite)
                .update());

        // Act & Assert
        assertThatThrownBy(() -> application(tenant).sql("EXEC rapports_interne.renouveler_compte :n, :m").param("n", identite)
                .param("m", motDePasse("x")).update())
                .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("introuvable");
    }

    @Test
    void doitRefuserUneIdentiteEntraHorsDuMotif() {
        // Arrange
        JdbcClient application = application(UUID.randomUUID());

        // Act & Assert
        assertThatThrownBy(() -> application.sql("EXEC rapports_interne.rattacher_identite 'dbo]; DROP USER x; --', 'x', 'x'").update())
                .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("identité Entra invalide");
    }

    @Test
    void doitNeRienConsignerQuandLIdentiteEntraEstInconnueDuServeur() {
        // Arrange
        UUID tenant = UUID.randomUUID();
        String identite = "analyste." + nouveauNom() + "@exemple.ca";

        // Act
        Throwable erreur = catchThrowable(() -> application(tenant).sql("EXEC rapports_interne.rattacher_identite :n, 'Power BI', 'pilote'")
                .param("n", identite).update());

        // Assert
        assertThat(erreur).isInstanceOf(DataAccessException.class);
        Long consignes = enTenant(tenant, jdbc -> jdbc.sql("SELECT COUNT_BIG(*) FROM rapports_interne.compte_odbc").query(Long.class)
                .single());
        assertThat(consignes).isZero();
    }

    @Test
    void doitSupprimerLUtilisateurQuandLaDestructionDuTenantEffaceLeCompte() {
        // Arrange
        UUID tenant = UUID.randomUUID();
        String compte = creerCompte(tenant);

        // Act
        enTenant(tenant, jdbc -> jdbc.sql("DELETE FROM rapports_interne.compte_odbc").update());

        // Assert
        assertThat(utilisateurs(compte)).isZero();
    }

    private static String creerCompte(UUID tenant) {
        String nom = nouveauNom();
        application(tenant).sql("EXEC rapports_interne.creer_compte :n, 'Analyste', 'analyste@essai', :m").param("n", nom)
                .param("m", motDePasse(nom)).update();
        return nom;
    }

    private static UUID creerSejour(UUID tenant, UUID usager) {
        UUID installation = UUID.randomUUID();
        UUID sejour = UUID.randomUUID();
        enTenant(tenant, jdbc -> {
            jdbc.sql("INSERT INTO organisation.installation (locataire_id, id, code, nom, active_du) "
                    + "VALUES (:t, :i, :c, 'Hôpital', '2026-01-01')").param("t", tenant).param("i", installation)
                    .param("c", "H" + sejour.toString().substring(0, 8)).update();
            return jdbc.sql("INSERT INTO parcours.sejour (locataire_id, id, patient_id, installation_id, numero_visite, admis_le) "
                    + "VALUES (:t, :s, :p, :i, :v, '2026-03-01T08:00:00')").param("t", tenant).param("s", sejour)
                    .param("p", usager).param("i", installation).param("v", sejour.toString().substring(0, 20)).update();
        });
        return sejour;
    }

    private static long utilisateurs(String compte) {
        return JdbcClient.create(BaseSqlServer.proprietaire()).sql("SELECT COUNT_BIG(*) FROM sys.database_principals WHERE name = :n")
                .param("n", compte).query(Long.class).single();
    }

    /** Session de l'API ({@code pci_application}) sur une connexion unique portant le tenant, comme le fait {@code PorteeLocataire}. */
    private static JdbcClient application(UUID tenant) {
        JdbcClient jdbc = JdbcClient.create(new SingleConnectionDataSource(BaseSqlServer.url(), BaseSqlServer.APPLICATION,
                BaseSqlServer.motDePasseApplication(), true));
        jdbc.sql("EXEC sp_set_session_context @key = N'app.locataire_id', @value = :t").param("t", tenant.toString()).update();
        return jdbc;
    }

    private static JdbcClient odbc(String compte) {
        return connexion(compte, motDePasse(compte));
    }

    private static JdbcClient connexion(String compte, String motDePasse) {
        return JdbcClient.create(new SingleConnectionDataSource(BaseSqlServer.url(), compte, motDePasse, true));
    }

    /**
     * Même forme que le générateur (Base64 URL d'au moins 32 caractères, trois familles), tirée d'une graine sans la contenir : la
     * politique de SQL Server refuse un mot de passe qui contient le nom de l'utilisateur.
     */
    private static String motDePasse(String graine) {
        return "Aa1-" + Base64.getUrlEncoder().withoutPadding().encodeToString(condensat(graine.getBytes(StandardCharsets.UTF_8)));
    }

    private static String nouveauNom() {
        byte[] octets = new byte[8];
        ThreadLocalRandom.current().nextBytes(octets);
        return "odbc_" + HexFormat.of().formatHex(octets);
    }

    private static String sha256(byte[] sel, UUID usager) {
        byte[] identifiant = usager.toString().getBytes(StandardCharsets.UTF_8);
        byte[] message = Arrays.copyOf(sel, sel.length + identifiant.length);
        System.arraycopy(identifiant, 0, message, sel.length, identifiant.length);
        return HexFormat.of().formatHex(condensat(message));
    }

    private static byte[] condensat(byte[] message) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(message);
        } catch (NoSuchAlgorithmException absent) {
            throw new IllegalStateException(absent);
        }
    }
}
