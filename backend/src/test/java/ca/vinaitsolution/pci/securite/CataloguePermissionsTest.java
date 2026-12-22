package ca.vinaitsolution.pci.securite;

import ca.vinaitsolution.pci.alerte.infrastructure.securite.ReglesAccesAlerte;
import ca.vinaitsolution.pci.analytique.infrastructure.securite.ReglesAccesAnalytique;
import ca.vinaitsolution.pci.audit.infrastructure.securite.ReglesAccesAudit;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAccesDocumentation;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAccesTechniques;
import ca.vinaitsolution.pci.configuration.infrastructure.securite.ReglesAccesConfiguration;
import ca.vinaitsolution.pci.eclosion.infrastructure.securite.ReglesAccesEclosion;
import ca.vinaitsolution.pci.evenement.infrastructure.securite.ReglesAccesEvenement;
import ca.vinaitsolution.pci.exposition.infrastructure.securite.ReglesAccesExposition;
import ca.vinaitsolution.pci.extraction.infrastructure.securite.ReglesAccesExtraction;
import ca.vinaitsolution.pci.identite.infrastructure.securite.ReglesAccesDemonstration;
import ca.vinaitsolution.pci.identite.infrastructure.securite.ReglesAccesIdentite;
import ca.vinaitsolution.pci.incident.infrastructure.securite.ReglesAccesIncident;
import ca.vinaitsolution.pci.integration.infrastructure.securite.ReglesAccesIntegration;
import ca.vinaitsolution.pci.laboratoire.infrastructure.securite.ReglesAccesLaboratoire;
import ca.vinaitsolution.pci.locataire.infrastructure.securite.ReglesAccesLocataire;
import ca.vinaitsolution.pci.mortalite.infrastructure.securite.ReglesAccesMortalite;
import ca.vinaitsolution.pci.notification.infrastructure.securite.ReglesAccesNotification;
import ca.vinaitsolution.pci.organisation.infrastructure.securite.ReglesAccesOrganisation;
import ca.vinaitsolution.pci.parcours.infrastructure.securite.ReglesAccesParcours;
import ca.vinaitsolution.pci.patient.infrastructure.securite.ReglesAccesPatient;
import ca.vinaitsolution.pci.portabilite.infrastructure.securite.ReglesAccesPortabilite;
import ca.vinaitsolution.pci.precaution.infrastructure.securite.ReglesAccesPrecaution;
import ca.vinaitsolution.pci.referentiel.infrastructure.securite.ReglesAccesReferentiel;
import ca.vinaitsolution.pci.retention.infrastructure.securite.ReglesAccesRetention;
import ca.vinaitsolution.pci.soutien.infrastructure.securite.ReglesAccesSoutien;
import ca.vinaitsolution.pci.surveillance.infrastructure.securite.ReglesAccesSurveillance;
import ca.vinaitsolution.pci.transmission.infrastructure.securite.ReglesAccesTransmission;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Catalogue des permissions déclaré par chaque module (MT-07, ADR 0007). Les codes sont persistés dans les rôles des tenants :
 * en retirer ou en renommer un rendrait une permission déjà attribuée inattribuable. Les règles de la plateforme
 * ({@code plateforme.*}), de la documentation et de la démonstration n'en déclarent aucune.
 */
class CataloguePermissionsTest {

    static Stream<Arguments> modules() {
        return Stream.of(
                Arguments.of(new ReglesAccesAlerte(), Set.of("alerte.lire", "alerte.accuser", "alerte.gerer", "alerte.administrer")),
                Arguments.of(new ReglesAccesAnalytique(), Set.of("analytique.lire", "analytique.administrer", "analytique.exporter-nominatif", "analytique.ventiler-medecin")),
                Arguments.of(new ReglesAccesAudit(), Set.of("audit.configuration.lire", "audit.configuration.exporter", "audit.consultations.lire", "audit.preuves.exporter")),
                Arguments.of(new ReglesAccesConfiguration(), Set.of("configuration.administrer", "configuration.formulaire.publier")),
                Arguments.of(new ReglesAccesDemonstration(), Set.<String>of()),
                Arguments.of(new ReglesAccesDocumentation(), Set.<String>of()),
                Arguments.of(new ReglesAccesEclosion(), Set.of("eclosion.lire", "eclosion.gerer", "eclosion.administrer")),
                Arguments.of(new ReglesAccesEvenement(), Set.of("evenement.lire", "evenement.saisir", "evenement.administrer")),
                Arguments.of(new ReglesAccesExposition(), Set.of("exposition.lire", "exposition.gerer", "exposition.administrer")),
                Arguments.of(new ReglesAccesExtraction(), Set.of("extraction.utiliser", "extraction.odbc.gerer")),
                Arguments.of(new ReglesAccesIdentite(), Set.of("identite.lire", "identite.administrer")),
                Arguments.of(new ReglesAccesIncident(), Set.of("securite.evenements.gerer")),
                Arguments.of(new ReglesAccesIntegration(), Set.of("integration.lire", "integration.administrer", "integration.recevoir", "integration.migrer")),
                Arguments.of(new ReglesAccesLaboratoire(), Set.of("laboratoire.lire", "laboratoire.administrer")),
                Arguments.of(new ReglesAccesLocataire(), Set.<String>of()),
                Arguments.of(new ReglesAccesMortalite(), Set.of("mortalite.lire", "mortalite.declarer")),
                Arguments.of(new ReglesAccesNotification(), Set.of("notification.administrer")),
                Arguments.of(new ReglesAccesOrganisation(), Set.of("organisation.lire", "organisation.administrer")),
                Arguments.of(new ReglesAccesParcours(), Set.of("parcours.lire")),
                Arguments.of(new ReglesAccesPatient(), Set.of("patient.lire", "patient.creer", "patient.identifiant.demasquer", "patient.fusion.defaire")),
                Arguments.of(new ReglesAccesPortabilite(), Set.of("portabilite.exporter")),
                Arguments.of(new ReglesAccesPrecaution(), Set.of("precaution.lire", "precaution.gerer", "precaution.administrer")),
                Arguments.of(new ReglesAccesReferentiel(), Set.of("referentiel.lire", "referentiel.administrer")),
                Arguments.of(new ReglesAccesRetention(), Set.of("retention.administrer", "retention.archives.lire")),
                Arguments.of(new ReglesAccesSoutien(), Set.<String>of()),
                Arguments.of(new ReglesAccesSurveillance(), Set.of("surveillance.lire", "surveillance.administrer", "surveillance.approuver", "surveillance.declarer", "surveillance.valider")),
                Arguments.of(new ReglesAccesTechniques(), Set.<String>of()),
                Arguments.of(new ReglesAccesTransmission(), Set.of("transmission.administrer", "transmission.saisir")));
    }

    @ParameterizedTest
    @MethodSource("modules")
    void doitDeclarerExactementLesPermissionsDuModule(ReglesAcces regles, Set<String> attendues) {
        // Act
        Set<String> declarees = regles.permissions();

        // Assert
        assertThat(declarees).containsExactlyInAnyOrderElementsOf(attendues);
    }
}
