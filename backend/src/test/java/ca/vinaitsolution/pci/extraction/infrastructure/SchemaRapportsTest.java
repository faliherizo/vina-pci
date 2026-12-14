package ca.vinaitsolution.pci.extraction.infrastructure;

import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ST-74 CA-1 (ADR 0064, E-119), vérifié dans le catalogue PostgreSQL : les vues du schéma {@code rapports} n'exposent ni nom, ni
 * identifiant d'usager, ni date de naissance, ni texte libre, ni auteur ; elles appartiennent à un rôle sans connexion ni contournement
 * de la RLS, et les comptes ODBC n'y ont que la lecture.
 */
class SchemaRapportsTest extends IntegrationPostgres {

    /** Colonnes interdites (E-119, B.10.10) : identité, identifiants d'usager, naissance, texte libre et auteurs. */
    private static final String INTERDITES = "nom|prenom|nam|patient_id|identifiant|naissance|numero_visite|dossier|notes|commentaire|"
            + "declare_par|ouverte_par|cloturee_par|leve_par|retire_par|cree_par|origine_resultat";

    @Test
    void doitExposerLesSixSujetsDeRapport() {
        // Act
        List<String> vues = proprietaire().sql("SELECT table_name FROM information_schema.views WHERE table_schema = 'rapports'")
                .query(String.class).list();

        // Assert
        assertThat(vues).containsExactlyInAnyOrder("cas", "portages", "precautions", "eclosions", "expositions", "sejours");
    }

    @Test
    void doitNExposerAucuneColonneIdentifianteNiTexteLibre() {
        // Act
        List<String> fautives = proprietaire().sql("SELECT table_name || '.' || column_name FROM information_schema.columns "
                + "WHERE table_schema = 'rapports' AND column_name ~ ?").params("^(" + INTERDITES + ")$").query(String.class).list();

        // Assert
        assertThat(fautives).isEmpty();
    }

    @Test
    void doitRepresenterLUsagerParUnPseudonymeDansChaqueSujetNominatif() {
        // Act
        List<String> vues = proprietaire().sql("SELECT table_name FROM information_schema.columns WHERE table_schema = 'rapports' "
                + "AND column_name = 'usager'").query(String.class).list();

        // Assert
        assertThat(vues).containsExactlyInAnyOrder("cas", "portages", "precautions", "expositions", "sejours");
    }

    @Test
    void doitConfierLesVuesAUnRoleSansConnexionNiContournement() {
        // Act
        List<Map<String, Object>> proprietaires = proprietaire().sql("SELECT DISTINCT v.viewowner, r.rolcanlogin, r.rolbypassrls, "
                + "r.rolsuper FROM pg_views v JOIN pg_roles r ON r.rolname = v.viewowner WHERE v.schemaname = 'rapports'")
                .query().listOfRows();

        // Assert
        assertThat(proprietaires).singleElement().satisfies(role -> assertThat(role).containsEntry("viewowner", "pci_rapports")
                .containsEntry("rolcanlogin", false).containsEntry("rolbypassrls", false).containsEntry("rolsuper", false));
    }

    @Test
    void doitNAccorderQueLaLectureAuxComptesOdbc() {
        // Act
        List<String> droits = proprietaire().sql("SELECT DISTINCT privilege_type FROM information_schema.role_table_grants "
                + "WHERE grantee = 'pci_odbc'").query(String.class).list();

        // Assert
        assertThat(droits).containsExactly("SELECT");
    }

    @Test
    void doitProtegerLesVuesParUneBarriereDeSecurite() {
        // Act
        List<String> sansBarriere = proprietaire().sql("SELECT c.relname FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace "
                + "WHERE n.nspname = 'rapports' AND c.relkind = 'v' AND NOT coalesce(c.reloptions::text LIKE '%security_barrier=true%', false)")
                .query(String.class).list();

        // Assert
        assertThat(sansBarriere).isEmpty();
    }

    @Test
    void doitLimiterLesTablesLuesParLesVuesAuTenantDuCompte() {
        // Act
        List<Map<String, Object>> politiques = proprietaire().sql("SELECT c.relname, count(*) FILTER (WHERE p.polpermissive) AS permissives, "
                + "count(*) FILTER (WHERE NOT p.polpermissive) AS restrictives FROM pg_policy p JOIN pg_class c ON c.oid = p.polrelid "
                + "WHERE p.polname LIKE 'rapports_%' AND p.polname <> 'rapports_session' GROUP BY c.relname").query().listOfRows();

        // Assert
        assertThat(politiques).hasSize(10).allSatisfy(table -> assertThat(table).containsEntry("permissives", 1L)
                .containsEntry("restrictives", 1L));
    }
}
