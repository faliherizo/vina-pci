package ca.vinaitsolution.pci.analytique;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.EvaluationResult;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * ST-37 (ADR 0046) : le nom d'un chirurgien est un renseignement nominatif de professionnel. Il n'apparaît qu'à l'écran du taux ventilé,
 * sous {@code analytique.ventiler-medecin} ; aucun export (cas dé-identifiés ou nominatifs, résultat agrégé) ne lit la ventilation par
 * intervention ni les chirurgiens du tenant.
 */
class ExportsSansChirurgienArchitectureTest {

    private static final JavaClasses CLASSES = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("ca.vinaitsolution.pci");

    @Test
    void doitTenirLesChirurgiensHorsDeTousLesExports() {
        // Act
        EvaluationResult resultat = noClasses().that().haveSimpleNameStartingWith("Exporter").or().haveSimpleNameStartingWith("Export")
                .should().dependOnClassesThat().haveSimpleName("VentilationInterventions")
                .orShould().dependOnClassesThat().haveSimpleName("ValeurInterventionVue")
                .orShould().dependOnClassesThat().haveSimpleName("ChirurgiensGestionnaire")
                .orShould().dependOnClassesThat().haveSimpleName("NommageChirurgiensGestionnaire")
                .evaluate(CLASSES);

        // Assert
        assertThat(resultat.hasViolation()).as(resultat.getFailureReport().toString()).isFalse();
    }
}
