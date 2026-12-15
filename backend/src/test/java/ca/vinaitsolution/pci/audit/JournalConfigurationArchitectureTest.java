package ca.vinaitsolution.pci.audit;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Règles exécutables du journal de configuration (MT-05, règle 6 ; ADR 0013) : la liste des commandes journalisées est fermée
 * (annexe A de la fiche) et aucune commande d'un module clinique n'est annotée (aucun renseignement de santé dans le journal).
 */
class JournalConfigurationArchitectureTest {

    private static final JavaClasses CLASSES = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("ca.vinaitsolution.pci");

    private static final Set<String> GESTIONNAIRES = Set.of("CreerTypeIdentifiantGestionnaire", "ActiverTypeIdentifiantGestionnaire",
            "DesactiverTypeIdentifiantGestionnaire", "CreerCatalogueGestionnaire", "CreerValeurCatalogueGestionnaire",
            "ModifierValeurCatalogueGestionnaire", "RetirerValeurCatalogueGestionnaire", "CreerCorrespondanceGestionnaire",
            "ModifierCatalogueGestionnaire", "SuspendreValeurCatalogueGestionnaire", "ReactiverValeurCatalogueGestionnaire",
            "RemplacerCorrespondanceGestionnaire", "CreerInstallationGestionnaire", "FermerInstallationGestionnaire",
            "CreerUniteGestionnaire", "DesignerCatalogueTypesGestionnaire", "CreerRoleGestionnaire", "ModifierRoleGestionnaire", "RetirerRoleGestionnaire", "InscrireUtilisateurGestionnaire",
            "ChangerEtatUtilisateurGestionnaire", "AttribuerRoleGestionnaire", "DefinirParametresSessionGestionnaire", "RattacherIdentiteGestionnaire",
            "DetacherIdentiteGestionnaire", "InviterUtilisateurGestionnaire", "AccepterInvitationGestionnaire", "RetirerAttributionGestionnaire",
            "CreerConnecteurGestionnaire", "ChangerEtatConnecteurGestionnaire", "DesignerParametresLaboratoireGestionnaire",
            "DesignerParametresSurveillanceGestionnaire", "DesignerCataloguesWorkflowGestionnaire", "DefinirReglesWorkflowGestionnaire",
            "CreerDefinitionGestionnaire", "RedigerVersionGestionnaire", "PublierVersionGestionnaire",
            "DesignerParametresAlerteGestionnaire", "DefinirSeuilNosocomialGestionnaire", "DesignerCatalogueGestionnaire", "DesignerParametresPrecautionGestionnaire", "DesignerParametresEclosionGestionnaire",
            "DefinirReglesSignalGestionnaire", "DesignerTypesExpositionGestionnaire", "DefinirDenombrementsGestionnaire",
            "CreerIndicateurGestionnaire", "ReviserIndicateurGestionnaire", "DefinirExerciceGestionnaire", "ExporterJournalGestionnaire",
            "DefinirTableauDeBordGestionnaire", "DefinirComplementAideGestionnaire", "RetirerComplementAideGestionnaire", "CreerFormulaireGestionnaire", "RedigerFormulaireGestionnaire", "PublierFormulaireGestionnaire",
            "DefinirDestinatairesGestionnaire", "DesignerAlertesComplicationGestionnaire", "DefinirDureesGestionnaire", "CompleterRubriquesGestionnaire", "CloreEvenementGestionnaire",
            "DefinirSeuilsGestionnaire", "DefinirDesignationGestionnaire", "DesignerCatalogueClientelesGestionnaire",
            "AttribuerClienteleGestionnaire", "DefinirTranchesAgeGestionnaire",
            "CreerCompteOdbcGestionnaire", "RenouvelerCompteOdbcGestionnaire", "RevoquerCompteOdbcGestionnaire",
            "RattacherIdentiteEntraGestionnaire");

    private static final List<String> MODULES_CLINIQUES = List.of(".patient.", ".parcours.");

    private static List<JavaMethod> annotees() {
        return CLASSES.stream().flatMap(classe -> classe.getMethods().stream())
                .filter(methode -> methode.isAnnotatedWith(ModificationConfiguration.class)).toList();
    }

    @Test
    void doitJournaliserExactementLesCommandesDeConfigurationListees() {
        // Act
        Set<String> classes = Set.copyOf(annotees().stream().map(methode -> methode.getOwner().getSimpleName()).toList());

        // Assert
        assertThat(classes).isEqualTo(GESTIONNAIRES);
    }

    @Test
    void doitExclureLesModulesCliniquesEtLesCommandesSurUnPatient() {
        // Act
        List<String> fautives = annotees().stream().map(methode -> methode.getOwner().getName())
                .filter(nom -> MODULES_CLINIQUES.stream().anyMatch(nom::contains) || nom.contains("Patient") || nom.contains("Cas")
                        && !nom.contains("Catalogue")).toList();

        // Assert
        assertThat(fautives).isEmpty();
    }
}
