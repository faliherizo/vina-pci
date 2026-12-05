package ca.vinaitsolution.pci.integration.api;

import ca.vinaitsolution.pci.integration.api.dto.DescriptionRepriseDemande;
import ca.vinaitsolution.pci.integration.api.dto.RepriseDemande;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Le contenu d'un fichier de reprise (identifiants de patients) n'apparaît jamais dans une trace de la demande (ST-47, R-8). */
class RepriseDemandeTest {

    @Test
    void doitTaireLeContenuDuFichierAuGabarit() {
        // Act
        String trace = new RepriseDemande("identifiant,agent,debut\nH-123,SARM,2025-03-14", "DOSSIER", "SPI", null).toString();

        // Assert
        assertThat(trace).isEqualTo("RepriseDemande[typeIdentifiant=DOSSIER, description=false, contenu=***]");
    }

    @Test
    void doitTaireLeContenuDUnFichierDecrit() {
        // Act
        String trace = new RepriseDemande("H-123;SARM", "DOSSIER", "SPI", new DescriptionRepriseDemande(";", Map.of(), null)).toString();

        // Assert
        assertThat(trace).isEqualTo("RepriseDemande[typeIdentifiant=DOSSIER, description=true, contenu=***]");
    }
}
