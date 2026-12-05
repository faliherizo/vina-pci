package ca.vinaitsolution.pci.patient.domaine;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.entite.FusionPatients;
import ca.vinaitsolution.pci.patient.domaine.service.ReunionDossiers;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.doublure.FusionRepositoryMemoire;
import ca.vinaitsolution.pci.patient.doublure.FusionsFabrique;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/** Dossiers réunis sous un dossier par les fusions actives (ST-38 b, R-1). */
class ReunionDossiersTest {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final PatientId survivant = FusionsFabrique.patient();
    private final PatientId absorbe = FusionsFabrique.patient();
    private final PatientId ancien = FusionsFabrique.patient();
    private final FusionRepositoryMemoire fusions = new FusionRepositoryMemoire();
    private final ReunionDossiers reunion = new ReunionDossiers(fusions);

    @Test
    void doitReunirLeSeulDossierSansFusion() {
        // Act
        List<PatientId> dossiers = reunion.dossiers(locataire, survivant);

        // Assert
        assertThat(dossiers).containsExactly(survivant);
    }

    @Test
    void doitReunirLesAbsorbesEnChaineApresLeDossierDemande() {
        // Arrange
        fusions.ajouter(FusionsFabrique.fusion(locataire, absorbe, ancien));
        fusions.ajouter(FusionsFabrique.fusion(locataire, survivant, absorbe));

        // Act
        List<PatientId> dossiers = reunion.dossiers(locataire, survivant);

        // Assert
        assertThat(dossiers).containsExactly(survivant, absorbe, ancien);
    }

    @Test
    void doitNeJamaisRemonterVersLeSurvivantDUnDossierAbsorbe() {
        // Arrange
        fusions.ajouter(FusionsFabrique.fusion(locataire, absorbe, ancien));
        fusions.ajouter(FusionsFabrique.fusion(locataire, survivant, absorbe));

        // Act
        List<PatientId> dossiers = reunion.dossiers(locataire, absorbe);

        // Assert
        assertThat(dossiers).containsExactly(absorbe, ancien);
    }

    @Test
    void doitOublierLeDossierDUneFusionDefaite() {
        // Arrange
        FusionPatients fusion = FusionsFabrique.fusion(locataire, survivant, absorbe);
        fusions.ajouter(fusion);
        fusion.defaire(FusionsFabrique.defusion());
        fusions.enregistrer(fusion);

        // Act
        List<PatientId> dossiers = reunion.dossiers(locataire, survivant);

        // Assert
        assertThat(dossiers).containsExactly(survivant);
    }

    @Test
    void doitReunirUneSeuleFoisUnDossierRevenuParUneDonneeCorrompue() {
        // Arrange
        fusions.ajouter(FusionsFabrique.fusion(locataire, survivant, absorbe));
        fusions.ajouter(FusionsFabrique.fusion(locataire, absorbe, survivant));

        // Act
        List<PatientId> dossiers = reunion.dossiers(locataire, survivant);

        // Assert
        assertThat(dossiers).containsExactly(survivant, absorbe);
    }

    @Test
    void doitReunirUneChaineDeSoixanteQuatreGenerations() {
        // Arrange
        List<PatientId> chaine = IntStream.rangeClosed(0, 64).mapToObj(rang -> FusionsFabrique.patient()).toList();
        IntStream.range(0, 64).forEach(rang -> fusions.ajouter(FusionsFabrique.fusion(locataire, chaine.get(rang), chaine.get(rang + 1))));

        // Act
        List<PatientId> dossiers = reunion.dossiers(locataire, chaine.getFirst());

        // Assert
        assertThat(dossiers).containsExactlyElementsOf(chaine);
    }

    @Test
    void doitInterrompreUneChaineDePlusDeSoixanteQuatreGenerations() {
        // Arrange
        List<PatientId> chaine = IntStream.rangeClosed(0, 65).mapToObj(rang -> FusionsFabrique.patient()).toList();
        IntStream.range(0, 65).forEach(rang -> fusions.ajouter(FusionsFabrique.fusion(locataire, chaine.get(rang), chaine.get(rang + 1))));

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> reunion.dossiers(locataire, chaine.getFirst()));
    }
}
