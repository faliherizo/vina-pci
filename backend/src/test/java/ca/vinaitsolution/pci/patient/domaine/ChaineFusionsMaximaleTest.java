package ca.vinaitsolution.pci.patient.domaine;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.service.ResolutionSurvivant;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.doublure.FusionRepositoryMemoire;
import ca.vinaitsolution.pci.patient.doublure.FusionsFabrique;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/** Résolution du survivant : une chaîne de 64 fusions est la longueur maximale parcourue, au-delà elle est tenue pour sans fin. */
class ChaineFusionsMaximaleTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final int MAILLONS = 64;

    /** Dossiers d'une chaîne : chacun absorbé par le suivant. */
    private static List<PatientId> chaine(FusionRepositoryMemoire fusions) {
        List<PatientId> dossiers = Stream.generate(FusionsFabrique::patient).limit(MAILLONS + 1).toList();
        IntStream.range(0, MAILLONS).forEach(rang ->
                fusions.ajouter(FusionsFabrique.fusion(LOCATAIRE, dossiers.get(rang + 1), dossiers.get(rang))));
        return dossiers;
    }

    @Test
    void doitTenirPourSansFinUneChaineDeSoixanteQuatreFusions() {
        // Arrange
        FusionRepositoryMemoire fusions = new FusionRepositoryMemoire();
        PatientId premier = chaine(fusions).getFirst();
        ResolutionSurvivant resolution = new ResolutionSurvivant(fusions);

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> resolution.survivant(LOCATAIRE, premier));
    }
}
