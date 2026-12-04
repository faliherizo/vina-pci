package ca.vinaitsolution.pci.locataire.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.port.ArretsEnVigueurLecture;
import ca.vinaitsolution.pci.locataire.application.port.AvisArretLecture;
import ca.vinaitsolution.pci.locataire.domaine.entite.AvisArret;
import ca.vinaitsolution.pci.locataire.domaine.port.AvisArretRepository;
import ca.vinaitsolution.pci.locataire.doublure.ArretFabrique;
import ca.vinaitsolution.pci.locataire.doublure.AvisArretContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat des avis d'arrêt contre PostgreSQL sous le rôle applicatif : console en portée plateforme, bandeau sous la RLS du tenant
 * (ST-41, R-5). Le rôle applicatif ne lit rien hors de ces deux portées.
 */
class AvisArretRepositoryAdaptateurTest extends IntegrationPostgres implements AvisArretContrat {

    @Autowired
    private AvisArretRepository avis;

    @Autowired
    private AvisArretLecture console;

    @Autowired
    private ArretsEnVigueurLecture bandeau;

    @Override
    public AvisArretRepository avis() {
        return avis;
    }

    @Override
    public AvisArretLecture console() {
        return console;
    }

    @Override
    public ArretsEnVigueurLecture bandeau() {
        return bandeau;
    }

    @Override
    public LocataireId tenantInscrit() {
        UUID locataire = UUID.randomUUID();
        Jetons.inscrire(locataire);
        return new LocataireId(locataire);
    }

    @Test
    void doitMasquerAuTenantLaCibleDesAutresTenantsParLaRls() {
        // Arrange
        LocataireId vise = tenantInscrit();
        AvisArret publie = ArretFabrique.publie(ArretFabrique.pour(vise, tenantInscrit()));
        avis.ajouter(publie);

        // Act
        List<String> visibles = ciblesVuesPar(vise, publie);

        // Assert
        assertThat(visibles).containsExactly(vise.valeur().toString());
    }

    /** Lecture directe sous le rôle applicatif, dans la portée du tenant : seule la RLS filtre (aucune clause sur le tenant). */
    private static List<String> ciblesVuesPar(LocataireId tenant, AvisArret publie) {
        SingleConnectionDataSource connexion = new SingleConnectionDataSource(POSTGRES.getJdbcUrl(), ROLE_APPLICATION, ROLE_APPLICATION, true);
        JdbcClient jdbc = JdbcClient.create(connexion);
        jdbc.sql("SELECT set_config('app.locataire_id', :tenant, false)").param("tenant", tenant.valeur().toString()).query(String.class)
                .single();
        List<String> visibles = jdbc.sql("SELECT CAST(locataire_vise AS VARCHAR(36)) FROM plateforme.avis_arret_cible WHERE avis_arret_id = :avis")
                .param("avis", publie.id().valeur()).query(String.class).list();
        connexion.destroy();
        return visibles;
    }
}
