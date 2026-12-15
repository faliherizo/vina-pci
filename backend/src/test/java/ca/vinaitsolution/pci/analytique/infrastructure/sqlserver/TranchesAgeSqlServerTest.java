package ca.vinaitsolution.pci.analytique.infrastructure.sqlserver;

import ca.vinaitsolution.pci.analytique.domaine.port.TranchesAgeRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.TranchesAge;
import ca.vinaitsolution.pci.analytique.doublure.TranchesAgeRepositoryContrat;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat des tranches d'âge sur SQL Server (ST-70 d), sous la politique de sécurité du tenant. */
class TranchesAgeSqlServerTest extends IntegrationSqlServer implements TranchesAgeRepositoryContrat {

    @Autowired
    private TranchesAgeRepository tranches;

    @Override
    public TranchesAgeRepository tranches() {
        return tranches;
    }

    @Test
    void doitRangerUneBorneParLigneDansLOrdre() {
        // Arrange
        UUID locataire = UUID.randomUUID();

        // Act
        tranches.enregistrer(new LocataireId(locataire), new TranchesAge(List.of(0, 18, 65)));

        // Assert
        List<Map<String, Object>> lignes = enTenant(locataire, jdbc -> jdbc.sql(
                "SELECT rang, borne FROM analytique.borne_tranche_age WHERE locataire_id = ? ORDER BY rang")
                .param(locataire).query().listOfRows());
        assertThat(lignes)
                .containsExactly(Map.of("rang", 1, "borne", 0), Map.of("rang", 2, "borne", 18), Map.of("rang", 3, "borne", 65));
    }
}
