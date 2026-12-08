package ca.vinaitsolution.pci.identiteoidc;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;

import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

/** Règles de dépendance du module (ADR 0002 appliqué à l'extension Keycloak, ADR 0055), rendues exécutables. */
class ArchitectureTest {

    private static final String RACINE = "ca.vinaitsolution.pci.identiteoidc";

    private static final JavaClasses CLASSES = new ClassFileImporter()
        .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
        .importPackages(RACINE);

    @Test
    void doitGarderLeDomaineIndependantDeKeycloakDeJakartaEtDeLAleatoireDuSysteme() {
        // Arrange
        ArchRule regle = noClasses().that().resideInAPackage(RACINE + ".domaine..")
            .should().dependOnClassesThat().resideInAnyPackage("org.keycloak..", "jakarta..", "javax..", "org.jboss..")
            .orShould().dependOnClassesThat().haveFullyQualifiedName("java.security.SecureRandom")
            .orShould().dependOnClassesThat().haveFullyQualifiedName("java.util.Random")
            .because("le domaine est pur : horloge et aléatoire lui sont injectés");

        // Act & Assert
        regle.check(CLASSES);
    }

    @Test
    void doitGarderLApplicationIndependanteDeTouteInfrastructure() {
        // Arrange
        ArchRule regle = noClasses().that().resideInAPackage(RACINE + ".application..")
            .should().dependOnClassesThat().resideInAnyPackage("org.keycloak..", "jakarta..", RACINE + ".infrastructure..");

        // Act & Assert
        regle.check(CLASSES);
    }

    @Test
    void doitFaireDependreLesCouchesVersLInterieur() {
        // Arrange
        ArchRule regle = layeredArchitecture().consideringOnlyDependenciesInLayers()
            .layer("Domaine").definedBy(RACINE + ".domaine..")
            .layer("Application").definedBy(RACINE + ".application..")
            .layer("Infrastructure").definedBy(RACINE + ".infrastructure..")
            .whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer()
            .whereLayer("Application").mayOnlyBeAccessedByLayers("Infrastructure")
            .whereLayer("Domaine").mayOnlyBeAccessedByLayers("Application", "Infrastructure");

        // Act & Assert
        regle.check(CLASSES);
    }

    @Test
    void doitRangerChaqueClasseDansUnPaquetDeResponsabilite() {
        // Arrange
        ArchRule regle = noClasses().should().resideInAnyPackage(RACINE, RACINE + ".domaine", RACINE + ".application",
            RACINE + ".infrastructure", RACINE + ".infrastructure.keycloak")
            .because("ADR 0002 : une responsabilité = un paquet (valeur, service, port, exception, commande/gestionnaire, adaptateur, config)");

        // Act & Assert
        regle.check(CLASSES);
    }
}
