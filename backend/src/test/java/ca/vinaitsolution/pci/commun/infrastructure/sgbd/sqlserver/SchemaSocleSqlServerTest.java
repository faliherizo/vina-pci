package ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver;

import ca.vinaitsolution.pci.commun.infrastructure.locataire.VariableSession;
import ca.vinaitsolution.pci.support.BaseSqlServer;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Schéma du socle sur SQL Server 2022 réel (ST-70 b, ADR 0067) : chaque table est protégée par une politique de sécurité, un tenant
 * ne voit ni n'écrit les lignes d'un autre, {@code pci_application} ne peut ni désactiver une politique ni altérer la preuve, et la
 * destruction d'un tenant (ADR 0017) se comporte comme la fonction PostgreSQL. Le contexte est posé par le vrai
 * {@link ContexteSessionSqlServer}.
 */
@Tag(IntegrationPostgres.ETIQUETTE)
class SchemaSocleSqlServerTest {

    private static final JdbcClient APPLICATION = JdbcClient.create(BaseSqlServer.application());
    private static final JdbcClient PROPRIETAIRE = JdbcClient.create(BaseSqlServer.proprietaire());
    private static final TransactionTemplate TRANSACTION =
            new TransactionTemplate(new DataSourceTransactionManager(BaseSqlServer.application()));
    private static final ContexteSessionSqlServer SESSION = new ContexteSessionSqlServer(APPLICATION);

    @Test
    void doitProtegerChaqueTablePortantUnTenantParUnFiltreEtDeuxBlocages() {
        // Arrange
        String requete = """
                SELECT s.name + '.' + t.name FROM sys.tables t JOIN sys.schemas s ON s.schema_id = t.schema_id
                JOIN sys.columns c ON c.object_id = t.object_id AND c.name = 'locataire_id'
                WHERE (SELECT COUNT(*) FROM sys.security_predicates p JOIN sys.security_policies sp ON sp.object_id = p.object_id
                       WHERE p.target_object_id = t.object_id AND sp.is_enabled = 1
                         AND (p.predicate_type = 0 OR p.operation IN (1, 2))) <> 3
                """;

        // Act
        List<String> nonProtegees = PROPRIETAIRE.sql(requete).query(String.class).list();

        // Assert
        assertThat(nonProtegees).isEmpty();
    }

    @Test
    void doitFiltrerToutesLesTablesHorsJournalDeLiquibase() {
        // Arrange
        String requete = """
                SELECT s.name + '.' + t.name FROM sys.tables t JOIN sys.schemas s ON s.schema_id = t.schema_id
                WHERE s.name <> 'dbo' AND NOT EXISTS (SELECT 1 FROM sys.security_predicates p
                    JOIN sys.security_policies sp ON sp.object_id = p.object_id
                    WHERE p.target_object_id = t.object_id AND p.predicate_type = 0 AND sp.is_enabled = 1)
                """;

        // Act
        List<String> sansFiltre = PROPRIETAIRE.sql(requete).query(String.class).list();

        // Assert
        assertThat(sansFiltre).isEmpty();
    }

    @Test
    void doitCacherLesRolesDUnAutreTenant() {
        // Arrange
        UUID locataire = UUID.randomUUID();
        creerRole(locataire, "conseillere");

        // Act
        long visibles = enTenant(UUID.randomUUID(), jdbc -> compterRoles());

        // Assert
        assertThat(visibles).isZero();
    }

    @Test
    void doitMontrerSesRolesAuTenant() {
        // Arrange
        UUID locataire = UUID.randomUUID();
        creerRole(locataire, "conseillere");

        // Act
        long visibles = enTenant(locataire, jdbc -> compterRoles());

        // Assert
        assertThat(visibles).isEqualTo(1);
    }

    @Test
    void doitNeRienMontrerSansTenantDeclare() {
        // Arrange
        creerRole(UUID.randomUUID(), "conseillere");

        // Act
        long visibles = TRANSACTION.execute(statut -> compterRoles());

        // Assert
        assertThat(visibles).isZero();
    }

    @Test
    void doitRefuserDEcrireUneLignePourUnAutreTenant() {
        // Arrange
        UUID autre = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> enTenant(UUID.randomUUID(), jdbc -> insererRole(autre, "intrus")))
                .isInstanceOf(DataAccessException.class)
                .hasMessageContaining("block predicate");
    }

    @Test
    void doitRefuserDeDeplacerUneLigneVersUnAutreTenant() {
        // Arrange
        UUID locataire = UUID.randomUUID();
        enTenant(locataire, jdbc -> jdbc.sql("INSERT INTO identite.parametres_session (locataire_id, inactivite_minutes) VALUES (:l, 30)")
                .param("l", locataire).update());

        // Act & Assert
        assertThatThrownBy(() -> enTenant(locataire, jdbc -> jdbc
                .sql("UPDATE identite.parametres_session SET locataire_id = NEWID() WHERE locataire_id = :l")
                .param("l", locataire).update()))
                .isInstanceOf(DataAccessException.class)
                .hasMessageContaining("block predicate");
    }

    @Test
    void doitInterdireALApplicationDeDesactiverUnePolitique() {
        // Arrange
        String desactiver = "ALTER SECURITY POLICY identite.isolation WITH (STATE = OFF)";

        // Act & Assert
        assertThatThrownBy(() -> APPLICATION.sql(desactiver).update())
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void doitInterdireALApplicationDEffacerLaPreuveDesConsultations() {
        // Arrange
        UUID locataire = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> enTenant(locataire, jdbc -> APPLICATION
                .sql("DELETE FROM audit.consultation_sensible WHERE locataire_id = :l").param("l", locataire).update()))
                .isInstanceOf(DataAccessException.class)
                .hasMessageContaining("permission");
    }

    @Test
    void doitDistinguerLaCasseDesCodesCommePostgresql() {
        // Arrange
        UUID locataire = UUID.randomUUID();
        creerRole(locataire, "conseillere");

        // Act
        creerRole(locataire, "CONSEILLERE");

        // Assert
        assertThat(rolesVusPar(locataire)).isEqualTo(2);
    }

    @Test
    void doitRefuserUneSecondeAttributionATousLeTenant() {
        // Arrange
        UUID locataire = UUID.randomUUID();
        UUID role = creerRole(locataire, "conseillere");
        UUID utilisateur = creerUtilisateur(locataire);
        attribuer(locataire, utilisateur, role);

        // Act & Assert
        assertThatThrownBy(() -> attribuer(locataire, utilisateur, role)).isInstanceOf(DataAccessException.class);
    }

    @Test
    void doitMontrerToutLeRegistreALaPorteePlateforme() {
        // Arrange
        inscrire(UUID.randomUUID(), null);
        inscrire(UUID.randomUUID(), null);

        // Act
        long inscrits = enPlateforme(jdbc -> APPLICATION.sql("SELECT COUNT(*) FROM locataire.locataire").query(Long.class).single());

        // Assert
        assertThat(inscrits).isGreaterThanOrEqualTo(2);
    }

    @Test
    void doitNeMontrerAuTenantQueSaLigneDuRegistre() {
        // Arrange
        UUID locataire = UUID.randomUUID();
        inscrire(locataire, null);
        inscrire(UUID.randomUUID(), null);

        // Act
        List<UUID> visibles = enTenant(locataire, jdbc -> APPLICATION.sql("SELECT locataire_id FROM locataire.locataire")
                .query(UUID.class).list());

        // Assert
        assertThat(visibles).containsExactly(locataire);
    }

    @Test
    void doitRefuserAuTenantDInscrireUnTenant() {
        // Arrange
        UUID locataire = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> enTenant(locataire, jdbc -> insererLocataire(locataire, null)))
                .isInstanceOf(DataAccessException.class)
                .hasMessageContaining("block predicate");
    }

    @Test
    void doitRefuserDeuxTenantsPourUnMemeEmetteur() {
        // Arrange
        String fournisseur = "{\"emetteur\":\"https://idp.exemple/" + UUID.randomUUID() + "\"}";
        inscrire(UUID.randomUUID(), fournisseur);

        // Act & Assert
        assertThatThrownBy(() -> inscrire(UUID.randomUUID(), fournisseur)).isInstanceOf(DataAccessException.class);
    }

    @Test
    void doitAdmettrePlusieursTenantsSansFournisseurDIdentite() {
        // Arrange
        inscrire(UUID.randomUUID(), null);

        // Act
        UUID second = inscrire(UUID.randomUUID(), null);

        // Assert
        assertThat(registreVuPar(second)).isEqualTo(1);
    }

    @Test
    void doitNeMontrerAuTenantQueLOffreDeSaLigne() {
        // Arrange
        UUID offre = creerOffre();
        UUID autreOffre = creerOffre();
        UUID locataire = inscrire(UUID.randomUUID(), null);
        enPlateforme(jdbc -> APPLICATION.sql("UPDATE locataire.locataire SET offre_id = :o WHERE locataire_id = :l")
                .param("o", offre).param("l", locataire).update());

        // Act
        List<UUID> visibles = enTenant(locataire, jdbc -> APPLICATION.sql("SELECT offre_id FROM plateforme.offre")
                .query(UUID.class).list());

        // Assert
        assertThat(visibles).containsExactly(offre).doesNotContain(autreOffre);
    }

    @Test
    void doitRefuserLaDestructionHorsPorteePlateforme() {
        // Arrange
        UUID locataire = inscrire(UUID.randomUUID(), null);

        // Act & Assert
        assertThatThrownBy(() -> enTenant(locataire, jdbc -> detruire(locataire)))
                .isInstanceOf(DataAccessException.class)
                .hasMessageContaining("portée plateforme exigée");
    }

    @Test
    void doitRefuserDeDetruireUnTenantActif() {
        // Arrange
        UUID locataire = inscrire(UUID.randomUUID(), null);

        // Act & Assert
        assertThatThrownBy(() -> enPlateforme(jdbc -> detruire(locataire)))
                .isInstanceOf(DataAccessException.class)
                .hasMessageContaining("tenant inconnu ou actif");
    }

    @Test
    void doitDetruireLesDonneesDuTenantSuspenduEnRespectantLesClesEtrangeres() {
        // Arrange
        UUID locataire = inscrire(UUID.randomUUID(), null);
        UUID role = creerRole(locataire, "conseillere");
        attribuer(locataire, creerUtilisateur(locataire), role);
        suspendre(locataire);

        // Act
        String decompte = enPlateforme(jdbc -> detruire(locataire));

        // Assert
        assertThat(decompte).contains("\"identite.role\":1", "\"identite.utilisateur\":1", "\"identite.attribution\":1");
    }

    @Test
    void doitEpargnerLesDonneesDesAutresTenantsALaDestruction() {
        // Arrange
        UUID locataire = inscrire(UUID.randomUUID(), null);
        UUID voisin = inscrire(UUID.randomUUID(), null);
        creerRole(locataire, "conseillere");
        creerRole(voisin, "conseillere");
        suspendre(locataire);

        // Act
        enPlateforme(jdbc -> detruire(locataire));

        // Assert
        assertThat(rolesVusPar(voisin)).isEqualTo(1);
    }

    @Test
    void doitMarquerLeTenantDetruitDansLeRegistre() {
        // Arrange
        UUID locataire = inscrire(UUID.randomUUID(), null);
        suspendre(locataire);

        // Act
        enPlateforme(jdbc -> detruire(locataire));

        // Assert
        assertThat(motifDeSuspension(locataire)).isEqualTo("Données détruites (MT-09 b)");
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

    private static long rolesVusPar(UUID locataire) {
        return enTenant(locataire, jdbc -> compterRoles());
    }

    private static long registreVuPar(UUID locataire) {
        return enTenant(locataire, jdbc -> jdbc.sql("SELECT COUNT(*) FROM locataire.locataire").query(Long.class).single());
    }

    private static String motifDeSuspension(UUID locataire) {
        return enPlateforme(jdbc -> jdbc.sql("SELECT motif_suspension FROM locataire.locataire WHERE locataire_id = :l")
                .param("l", locataire).query(String.class).single());
    }

    private static long compterRoles() {
        return APPLICATION.sql("SELECT COUNT(*) FROM identite.role").query(Long.class).single();
    }

    private static int insererRole(UUID locataire, String code) {
        return APPLICATION.sql("INSERT INTO identite.role (locataire_id, id, code, nom) VALUES (:l, NEWID(), :c, :c)")
                .param("l", locataire).param("c", code).update();
    }

    private static UUID creerRole(UUID locataire, String code) {
        UUID role = UUID.randomUUID();
        enTenant(locataire, jdbc -> jdbc.sql("INSERT INTO identite.role (locataire_id, id, code, nom) VALUES (:l, :id, :c, :c)")
                .param("l", locataire).param("id", role).param("c", code).update());
        return role;
    }

    private static UUID creerUtilisateur(UUID locataire) {
        UUID utilisateur = UUID.randomUUID();
        enTenant(locataire, jdbc -> jdbc.sql("""
                        INSERT INTO identite.utilisateur (locataire_id, id, sujet, nom_affiche, est_actif)
                        VALUES (:l, :id, :sujet, 'Essai', 1)""")
                .param("l", locataire).param("id", utilisateur).param("sujet", utilisateur.toString()).update());
        return utilisateur;
    }

    private static void attribuer(UUID locataire, UUID utilisateur, UUID role) {
        enTenant(locataire, jdbc -> jdbc.sql("""
                        INSERT INTO identite.attribution (locataire_id, id, utilisateur_id, role_id) VALUES (:l, NEWID(), :u, :r)""")
                .param("l", locataire).param("u", utilisateur).param("r", role).update());
    }

    private static int insererLocataire(UUID locataire, String fournisseur) {
        return APPLICATION.sql("""
                        INSERT INTO locataire.locataire (locataire_id, code, nom, langues_actives, fuseau_horaire,
                            administrateur_initial, fournisseur_identite)
                        VALUES (:l, :code, 'Essai', 'fr-CA', 'America/Toronto', 'essai', :f)""")
                .param("l", locataire).param("code", locataire.toString().substring(0, 30)).param("f", fournisseur).update();
    }

    private static UUID inscrire(UUID locataire, String fournisseur) {
        enPlateforme(jdbc -> insererLocataire(locataire, fournisseur));
        return locataire;
    }

    private static void suspendre(UUID locataire) {
        enPlateforme(jdbc -> jdbc.sql("UPDATE locataire.locataire SET motif_suspension = 'Fin de contrat' WHERE locataire_id = :l")
                .param("l", locataire).update());
    }

    private static UUID creerOffre() {
        UUID offre = UUID.randomUUID();
        enPlateforme(jdbc -> jdbc.sql("INSERT INTO plateforme.offre (offre_id, code, nom, licences_incluses) VALUES (:o, :c, 'Offre', 10)")
                .param("o", offre).param("c", offre.toString().substring(0, 30)).update());
        return offre;
    }

    private static String detruire(UUID locataire) {
        return APPLICATION.sql("EXEC locataire.detruire_tenant @p_locataire = :l").param("l", locataire).query(String.class).single();
    }
}
