package ca.vinaitsolution.pci.retention.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.retention.domaine.entite.DureesRetention;
import ca.vinaitsolution.pci.retention.domaine.port.DureesRetentionRepository;
import ca.vinaitsolution.pci.retention.domaine.valeur.CategorieRetention;
import ca.vinaitsolution.pci.retention.doublure.DureesRetentionRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat des politiques de conservation sur SQL Server (ST-70 d) ; une catégorie retirée ou une durée hors bornes est ignorée. */
class DureesRetentionSqlServerTest extends IntegrationSqlServer implements DureesRetentionRepositoryContrat {

    @Autowired
    private DureesRetentionRepository politiques;

    @Override
    public DureesRetentionRepository politiques() {
        return politiques;
    }

    @Test
    void doitIgnorerUneCategorieRetireeEtUneDureeDevenueHorsBornes() {
        // Arrange
        UUID locataire = UUID.randomUUID();
        enTenant(locataire, jdbc -> jdbc.sql("INSERT INTO retention.politique (locataire_id, durees) VALUES (:l, "
                + "'{\"RETIREE\": 30, \"CONSULTATIONS_SENSIBLES\": 10, \"NOTIFICATIONS\": 60}')").param("l", locataire).update());

        // Act
        DureesRetention politique = politiques.charger(new LocataireId(locataire));

        // Assert
        assertThat(politique.durees()).isEqualTo(Map.of(CategorieRetention.NOTIFICATIONS, 60));
    }
}
