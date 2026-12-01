package ca.vinaitsolution.pci.integration.api;

import ca.vinaitsolution.pci.integration.api.dto.LotMigrationDemande;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Le contenu d'un lot (renseignements de santé) n'apparaît jamais dans une trace de la demande (ST-10, règle 11 du projet). */
class LotMigrationDemandeTest {

    @Test
    void doitTaireLeContenuDuLot() {
        // Act
        String trace = new LotMigrationDemande("MSH|^~\\&|CLINIBASE\rPID|1||H-123||Tremblay^Jeanne", "HL7", null).toString();

        // Assert
        assertThat(trace).isEqualTo("LotMigrationDemande[format=HL7, contenu=***]");
    }
}
