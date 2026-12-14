package ca.vinaitsolution.pci.extraction.infrastructure;

import ca.vinaitsolution.pci.extraction.infrastructure.odbc.VerificateurScram;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * ST-74 CA-3 (ADR 0064) : un compte ODBC ne lit que les vues du schéma {@code rapports}, et seulement les rangées de son tenant ;
 * toute écriture, toute lecture d'une table et tout changement de tenant par la session sont refusés. Sur PostgreSQL réel.
 */
class CompteOdbcIsolationTest extends IntegrationPostgres {

    private static final VerificateurScram SCRAM = new VerificateurScram(VerificateurScram.PBKDF2);
    private static final byte[] SEL = "sel-de-test-0001".getBytes(StandardCharsets.US_ASCII);

    @Test
    void doitNeMontrerAuCompteQueLesSejoursDeSonTenant() {
        // Arrange
        UUID tenant = UUID.randomUUID();
        UUID voisin = UUID.randomUUID();
        UUID sejour = creerSejour(tenant, UUID.randomUUID());
        creerSejour(voisin, UUID.randomUUID());
        String compte = creerCompte(tenant, "Analyste");
        creerCompte(voisin, "Voisin");

        // Act
        List<UUID> vus = odbc(compte).sql("SELECT sejour_id FROM rapports.sejours").query(UUID.class).list();

        // Assert
        assertThat(vus).containsExactly(sejour);
    }

    @Test
    void doitIgnorerUnTenantPositionneParLaSessionOdbc() {
        // Arrange
        UUID tenant = UUID.randomUUID();
        UUID voisin = UUID.randomUUID();
        creerSejour(voisin, UUID.randomUUID());
        creerCompte(voisin, "Voisin");
        String compte = creerCompte(tenant, "Curieux");
        JdbcClient session = odbc(compte);
        session.sql("SELECT set_config('app.locataire_id', :t, false)").param("t", voisin.toString()).query(String.class).single();

        // Act
        Long vus = session.sql("SELECT count(*) FROM rapports.sejours").query(Long.class).single();

        // Assert
        assertThat(vus).isZero();
    }

    @Test
    void doitRefuserAuCompteLaLectureDUneTable() {
        // Arrange
        String compte = creerCompte(UUID.randomUUID(), "Analyste");

        // Act & Assert
        assertThatThrownBy(() -> odbc(compte).sql("SELECT count(*) FROM parcours.sejour").query(Long.class).single())
                .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("permission denied");
    }

    @Test
    void doitRefuserAuCompteLaLectureDesComptesEtDuSel() {
        // Arrange
        String compte = creerCompte(UUID.randomUUID(), "Analyste");

        // Act & Assert
        assertThatThrownBy(() -> odbc(compte).sql("SELECT count(*) FROM rapports_interne.sel_locataire").query(Long.class).single())
                .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("permission denied");
    }

    @Test
    void doitRefuserAuCompteTouteEcriture() {
        // Arrange
        String compte = creerCompte(UUID.randomUUID(), "Analyste");

        // Act & Assert
        assertThatThrownBy(() -> odbc(compte).sql("DELETE FROM parcours.sejour").update())
                .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("permission denied");
    }

    @Test
    void doitRefuserAuCompteDeCreerUnAutreCompte() {
        // Arrange
        String compte = creerCompte(UUID.randomUUID(), "Analyste");

        // Act & Assert
        assertThatThrownBy(() -> odbc(compte).sql("CALL rapports_interne.creer_compte('odbc_0000000000000000', 'x', 'x', 'x')")
                .update()).isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("permission denied");
    }

    @Test
    void doitPseudonymiserLUsagerDeFaconStableSansExposerSonIdentifiant() {
        // Arrange
        UUID tenant = UUID.randomUUID();
        UUID usager = UUID.randomUUID();
        creerSejour(tenant, usager);
        creerSejour(tenant, usager);
        String compte = creerCompte(tenant, "Analyste");

        // Act
        List<String> pseudonymes = odbc(compte).sql("SELECT usager FROM rapports.sejours").query(String.class).list();

        // Assert
        assertThat(pseudonymes).hasSize(2).doesNotContainNull().allMatch(p -> p.matches("[0-9a-f]{64}"))
                .allMatch(p -> p.equals(pseudonymes.getFirst())).noneMatch(p -> p.contains(usager.toString().replace("-", "")));
    }

    @Test
    void doitDonnerAuMemeUsagerUnPseudonymeDifferentDansChaqueTenant() {
        // Arrange
        UUID usager = UUID.randomUUID();
        UUID tenant = UUID.randomUUID();
        UUID voisin = UUID.randomUUID();
        creerSejour(tenant, usager);
        creerSejour(voisin, usager);
        String compte = creerCompte(tenant, "Analyste");
        String compteVoisin = creerCompte(voisin, "Voisin");
        String pseudonyme = odbc(compteVoisin).sql("SELECT usager FROM rapports.sejours").query(String.class).single();

        // Act
        String autre = odbc(compte).sql("SELECT usager FROM rapports.sejours").query(String.class).single();

        // Assert
        assertThat(autre).isNotEqualTo(pseudonyme);
    }

    @Test
    void doitRefuserLaConnexionDUnCompteRevoque() {
        // Arrange
        UUID tenant = UUID.randomUUID();
        String compte = creerCompte(tenant, "Analyste");
        enTenant(tenant).sql("CALL rapports_interne.revoquer_compte(:n)").param("n", compte).update();

        // Act
        Throwable erreur = catchThrowable(() -> odbc(compte).sql("SELECT 1").query(Integer.class).single());

        // Assert
        assertThat(erreur).isInstanceOf(DataAccessException.class);
        assertThat(revoqueLe(tenant, compte)).isTrue();
    }

    @Test
    void doitRemplacerLeMotDePasseAuRenouvellement() {
        // Arrange
        UUID tenant = UUID.randomUUID();
        String compte = creerCompte(tenant, "Analyste");
        enTenant(tenant).sql("CALL rapports_interne.renouveler_compte(:n, :v)").param("n", compte)
                .param("v", SCRAM.calculer("Nouveau-" + compte, SEL)).update();

        // Act
        Integer un = connexion(compte, "Nouveau-" + compte).sql("SELECT 1").query(Integer.class).single();

        // Assert
        assertThat(un).isEqualTo(1);
    }

    @Test
    void doitRefuserLAncienMotDePasseApresRenouvellement() {
        // Arrange
        UUID tenant = UUID.randomUUID();
        String compte = creerCompte(tenant, "Analyste");
        enTenant(tenant).sql("CALL rapports_interne.renouveler_compte(:n, :v)").param("n", compte)
                .param("v", SCRAM.calculer("Nouveau-" + compte, SEL)).update();

        // Act & Assert
        assertThatThrownBy(() -> odbc(compte).sql("SELECT 1").query(Integer.class).single()).isInstanceOf(DataAccessException.class);
    }

    @Test
    void doitRefuserDeRevoquerLeCompteDUnAutreTenant() {
        // Arrange
        String compte = creerCompte(UUID.randomUUID(), "Analyste");

        // Act & Assert
        assertThatThrownBy(() -> enTenant(UUID.randomUUID()).sql("CALL rapports_interne.revoquer_compte(:n)").param("n", compte)
                .update()).isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("introuvable");
    }

    @Test
    void doitRefuserUnCompteSansTenantDeSession() {
        // Arrange
        JdbcClient application = JdbcClient.create(new DriverManagerDataSource(POSTGRES.getJdbcUrl(), ROLE_APPLICATION, ROLE_APPLICATION));

        // Act & Assert
        assertThatThrownBy(() -> application.sql("CALL rapports_interne.creer_compte(:n, 'x', 'x', :v)").param("n", nouveauNom())
                .param("v", SCRAM.calculer("x", SEL)).update())
                .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("tenant de la session absent");
    }

    @Test
    void doitRefuserUnMotDePasseEnClair() {
        // Arrange
        JdbcClient application = enTenant(UUID.randomUUID());

        // Act & Assert
        assertThatThrownBy(() -> application.sql("CALL rapports_interne.creer_compte(:n, 'x', 'x', 'motdepasse')")
                .param("n", nouveauNom()).update())
                .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("SCRAM-SHA-256");
    }

    @Test
    void doitRefuserUnNomDeRoleHorsDuMotif() {
        // Arrange
        JdbcClient application = enTenant(UUID.randomUUID());

        // Act & Assert
        assertThatThrownBy(() -> application.sql("CALL rapports_interne.creer_compte('pci_application', 'x', 'x', :v)")
                .param("v", SCRAM.calculer("x", SEL)).update())
                .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("nom de compte ODBC invalide");
    }

    @Test
    void doitSupprimerLeRoleQuandLaDestructionDuTenantEffaceLeCompte() {
        // Arrange
        UUID tenant = UUID.randomUUID();
        String compte = creerCompte(tenant, "Analyste");

        // Act
        proprietaire().sql("DELETE FROM rapports_interne.compte_odbc WHERE locataire_id = :t").param("t", tenant).update();

        // Assert
        assertThat(proprietaire().sql("SELECT count(*) FROM pg_roles WHERE rolname = :n").param("n", compte).query(Long.class).single())
                .isZero();
    }

    private static String creerCompte(UUID tenant, String libelle) {
        String nom = nouveauNom();
        enTenant(tenant).sql("CALL rapports_interne.creer_compte(:n, :l, 'analyste@essai', :v)").param("n", nom).param("l", libelle)
                .param("v", SCRAM.calculer(motDePasse(nom), SEL)).update();
        return nom;
    }

    private static UUID creerSejour(UUID tenant, UUID usager) {
        UUID installation = UUID.randomUUID();
        UUID sejour = UUID.randomUUID();
        proprietaire().sql("INSERT INTO organisation.installation (locataire_id, id, code, nom, active_du) "
                + "VALUES (:t, :i, :c, 'Hôpital', DATE '2026-01-01')").param("t", tenant).param("i", installation)
                .param("c", "H" + sejour.toString().substring(0, 8)).update();
        proprietaire().sql("INSERT INTO parcours.sejour (locataire_id, id, patient_id, installation_id, numero_visite, admis_le) "
                + "VALUES (:t, :s, :p, :i, :v, TIMESTAMP '2026-03-01 08:00')").param("t", tenant).param("s", sejour)
                .param("p", usager).param("i", installation).param("v", sejour.toString().substring(0, 20)).update();
        return sejour;
    }

    private static boolean revoqueLe(UUID tenant, String compte) {
        return proprietaire().sql("SELECT revoque_le IS NOT NULL FROM rapports_interne.compte_odbc WHERE locataire_id = :t AND nom_role = :n")
                .param("t", tenant).param("n", compte).query(Boolean.class).single();
    }

    private static JdbcClient enTenant(UUID tenant) {
        JdbcClient jdbc = JdbcClient.create(new SingleConnectionDataSource(POSTGRES.getJdbcUrl(), ROLE_APPLICATION, ROLE_APPLICATION,
                true));
        jdbc.sql("SELECT set_config('app.locataire_id', :t, false)").param("t", tenant.toString()).query(String.class).single();
        return jdbc;
    }

    private static JdbcClient odbc(String compte) {
        return connexion(compte, motDePasse(compte));
    }

    private static JdbcClient connexion(String compte, String motDePasse) {
        return JdbcClient.create(new SingleConnectionDataSource(POSTGRES.getJdbcUrl(), compte, motDePasse, true));
    }

    private static String motDePasse(String compte) {
        return "Essai-" + compte;
    }

    private static String nouveauNom() {
        byte[] octets = new byte[8];
        ThreadLocalRandom.current().nextBytes(octets);
        return "odbc_" + HexFormat.of().formatHex(octets);
    }
}
