package ca.vinaitsolution.pci.patient.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat observable du port publié EquivalencesPatients (ST-38 b, R-1, R-2), exécuté contre la doublure offerte aux autres modules et
 * contre l'adaptateur réel (PostgreSQL).
 */
public interface EquivalencesPatientsContrat {

    EquivalencesPatients equivalences();

    LocataireId locataire();

    /** Un dossier du tenant (UUID textuel). */
    String dossier();

    /** Applique une fusion active : {@code survivant} absorbe {@code absorbe}. */
    void fusionner(String survivant, String absorbe);

    @Test
    default void doitNeReunirQueLuiMemeUnDossierSansFusion() {
        // Arrange
        String dossier = dossier();

        // Act
        List<String> reunis = equivalences().dossiersReunis(locataire(), dossier);

        // Assert
        assertThat(reunis).containsExactly(dossier);
    }

    @Test
    default void doitReunirLesAbsorbesEnChaineApresLeDossierDemande() {
        // Arrange
        String survivant = dossier();
        String absorbe = dossier();
        String ancien = dossier();
        fusionner(absorbe, ancien);
        fusionner(survivant, absorbe);

        // Act
        List<String> reunis = equivalences().dossiersReunis(locataire(), survivant);

        // Assert
        assertThat(reunis).containsExactly(survivant, absorbe, ancien);
    }

    @Test
    default void doitNeReunirQueLuiMemeDansUnAutreTenant() {
        // Arrange
        String survivant = dossier();
        fusionner(survivant, dossier());

        // Act
        List<String> reunis = equivalences().dossiersReunis(new LocataireId(UUID.randomUUID()), survivant);

        // Assert
        assertThat(reunis).containsExactly(survivant);
    }
}
