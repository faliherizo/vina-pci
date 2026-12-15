package ca.vinaitsolution.pci.configuration.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.configuration.domaine.entite.TableauDeBord;
import ca.vinaitsolution.pci.configuration.domaine.port.TableauDeBordRepository;
import ca.vinaitsolution.pci.configuration.doublure.TableauDeBordRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat du tableau de bord sur SQL Server (ST-70 d) ; un indicateur retiré du code est ignoré à la lecture. */
class TableauDeBordSqlServerTest extends IntegrationSqlServer implements TableauDeBordRepositoryContrat {

    @Autowired
    private TableauDeBordRepository tableaux;

    @Override
    public TableauDeBordRepository tableaux() {
        return tableaux;
    }

    @Test
    void doitIgnorerUnIndicateurRetireDuCode() {
        // Arrange
        UUID locataire = UUID.randomUUID();
        enTenant(locataire, jdbc -> jdbc.sql("INSERT INTO configuration.tableau_de_bord (locataire_id, indicateurs) "
                + "VALUES (:l, '[\"RETIRE\", \"SIGNAUX\"]')")
                .param("l", locataire).update());

        // Act
        Optional<TableauDeBord> tableau = tableaux.charger(new LocataireId(locataire));

        // Assert
        assertThat(tableau).get().satisfies(lu -> assertThat(lu.indicateurs()).extracting(Enum::name).containsExactly("SIGNAUX"));
    }

    @Test
    void doitIgnorerUneCompositionDevenueVide() {
        // Arrange
        UUID locataire = UUID.randomUUID();
        enTenant(locataire, jdbc -> jdbc.sql("INSERT INTO configuration.tableau_de_bord (locataire_id, indicateurs) "
                + "VALUES (:l, '[\"RETIRE\"]')")
                .param("l", locataire).update());

        // Act
        Optional<TableauDeBord> tableau = tableaux.charger(new LocataireId(locataire));

        // Assert
        assertThat(tableau).isEmpty();
    }
}
