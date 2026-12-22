package ca.vinaitsolution.pci.patient.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.entite.FusionPatients;
import ca.vinaitsolution.pci.patient.domaine.port.FusionRepository;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat observable du port FusionRepository (ST-38), exécuté contre la doublure et contre PostgreSQL. */
public interface FusionRepositoryContrat {

    FusionRepository fusions();

    /** Locataire dont les deux patients existent (la base exige des patients réels). */
    LocataireId locataire();

    PatientId patient();

    @Test
    default void doitRetrouverUneFusionAjoutee() {
        // Arrange
        FusionPatients fusion = FusionsFabrique.fusion(locataire(), patient(), patient());
        fusions().ajouter(fusion);

        // Act
        Optional<FusionPatients> trouvee = fusions().trouver(locataire(), fusion.id());

        // Assert
        assertThat(trouvee).get().satisfies(lue -> {
            assertThat(lue.parties()).isEqualTo(fusion.parties());
            assertThat(lue.historique()).isEqualTo(fusion.historique());
            assertThat(lue.estActive()).isTrue();
        });
    }

    @Test
    default void doitDesignerLaFusionActiveQuiAbsorbeUnDossier() {
        // Arrange
        PatientId absorbe = patient();
        FusionPatients fusion = FusionsFabrique.fusion(locataire(), patient(), absorbe);
        fusions().ajouter(fusion);

        // Act
        Optional<FusionPatients> active = fusions().activeAbsorbant(locataire(), absorbe);

        // Assert
        assertThat(active).get().extracting(FusionPatients::id).isEqualTo(fusion.id());
    }

    @Test
    default void doitEnregistrerLaDefusionQuiLibereLAbsorbe() {
        // Arrange
        PatientId absorbe = patient();
        FusionPatients fusion = FusionsFabrique.fusion(locataire(), patient(), absorbe);
        fusions().ajouter(fusion);
        fusion.defaire(FusionsFabrique.defusion());

        // Act
        fusions().enregistrer(fusion);

        // Assert
        assertThat(fusions().activeAbsorbant(locataire(), absorbe)).isEmpty();
        assertThat(fusions().trouver(locataire(), fusion.id())).get()
                .satisfies(lue -> assertThat(lue.historique().defusion()).contains(FusionsFabrique.defusion()));
    }

    @Test
    default void doitTaireLesFusionsDUnAutreTenant() {
        // Arrange
        FusionPatients fusion = FusionsFabrique.fusion(locataire(), patient(), patient());
        fusions().ajouter(fusion);
        LocataireId autre = new LocataireId(UUID.randomUUID());

        // Act
        Optional<FusionPatients> trouvee = fusions().trouver(autre, fusion.id());

        // Assert
        assertThat(trouvee).isEmpty();
        assertThat(fusions().activeAbsorbant(autre, fusion.parties().absorbe())).isEmpty();
    }

    @Test
    default void doitAjouterUneFusionDejaDefaiteAvecSaDefusion() {
        // Arrange
        PatientId absorbe = patient();
        FusionPatients fusion = FusionsFabrique.fusion(locataire(), patient(), absorbe);
        fusion.defaire(FusionsFabrique.defusion());

        // Act
        fusions().ajouter(fusion);

        // Assert
        assertThat(fusions().activeAbsorbant(locataire(), absorbe)).isEmpty();
        assertThat(fusions().trouver(locataire(), fusion.id())).get()
                .satisfies(lue -> assertThat(lue.historique().defusion()).contains(FusionsFabrique.defusion()));
    }

    @Test
    default void doitListerLesAbsorbesActifsDesSurvivantsDonnes() {
        // Arrange
        PatientId premier = patient();
        PatientId second = patient();
        PatientId absorbeDuPremier = patient();
        PatientId absorbeDuSecond = patient();
        PatientId defusionne = patient();
        fusions().ajouter(FusionsFabrique.fusion(locataire(), premier, absorbeDuPremier));
        fusions().ajouter(FusionsFabrique.fusion(locataire(), second, absorbeDuSecond));
        FusionPatients defaite = FusionsFabrique.fusion(locataire(), premier, defusionne);
        fusions().ajouter(defaite);
        defaite.defaire(FusionsFabrique.defusion());
        fusions().enregistrer(defaite);

        // Act
        List<PatientId> absorbes = fusions().absorbesActifs(locataire(), Set.of(premier, second));

        // Assert
        assertThat(absorbes).containsExactlyInAnyOrder(absorbeDuPremier, absorbeDuSecond);
    }

    @Test
    default void doitTaireLesAbsorbesDUnAutreTenant() {
        // Arrange
        PatientId survivant = patient();
        fusions().ajouter(FusionsFabrique.fusion(locataire(), survivant, patient()));

        // Act
        List<PatientId> absorbes = fusions().absorbesActifs(new LocataireId(UUID.randomUUID()), Set.of(survivant));

        // Assert
        assertThat(absorbes).isEmpty();
    }

    @Test
    default void doitRendreAucunAbsorbeSansSurvivantDemande() {
        // Arrange
        fusions().ajouter(FusionsFabrique.fusion(locataire(), patient(), patient()));

        // Act
        List<PatientId> absorbes = fusions().absorbesActifs(locataire(), Set.of());

        // Assert
        assertThat(absorbes).isEmpty();
    }
}
