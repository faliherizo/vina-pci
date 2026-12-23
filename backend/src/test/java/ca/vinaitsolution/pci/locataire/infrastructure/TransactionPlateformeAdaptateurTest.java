package ca.vinaitsolution.pci.locataire.infrastructure;

import ca.vinaitsolution.pci.locataire.application.port.TransactionPlateforme;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

import static org.assertj.core.api.Assertions.assertThat;

/** Transaction de la console (ADR 0011) : le traitement s'exécute sous la portée plateforme, et son résultat est rendu tel quel. */
class TransactionPlateformeAdaptateurTest extends IntegrationPostgres {

    @Autowired
    private TransactionPlateforme transaction;

    @Autowired
    private JdbcClient jdbc;

    @Test
    void doitExecuterLeTraitementSousLaPorteePlateformeEtRendreSonResultat() {
        // Act
        String portee = transaction.executer(() -> jdbc.sql("SELECT current_setting('app.portee', true)").query(String.class).single());

        // Assert
        assertThat(portee).isEqualTo("plateforme");
    }
}
