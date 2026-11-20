package ca.vinaitsolution.pci.surveillance.application;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.vue.SejourRefVue;
import ca.vinaitsolution.pci.surveillance.application.commande.DefinirSeuilNosocomialCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.AcquisitionCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DefinirSeuilNosocomialGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.requete.LireSeuilNosocomialRequete;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.LireSeuilNosocomialGestionnaire;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceMemoire;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsSurveillanceFixes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Seuil d'acquisition nosocomiale du tenant et qualification des cas (ST-17 : CA-4 ; règle 4). */
class AcquisitionCasTest {

    private static final LocalDate DEBUT = LocalDate.parse("2026-11-05");

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final SurveillanceMemoire memoire = new SurveillanceMemoire();
    private final VoisinsSurveillanceFixes sejours = new VoisinsSurveillanceFixes();
    private final DefinirSeuilNosocomialGestionnaire definition = new DefinirSeuilNosocomialGestionnaire(memoire);
    private final LireSeuilNosocomialGestionnaire lecture = new LireSeuilNosocomialGestionnaire(memoire);
    private final AcquisitionCasGestionnaire acquisition = new AcquisitionCasGestionnaire(memoire, sejours);
    private final UUID patient = UUID.randomUUID();

    @Test
    void doitLireUnSeuilAbsentParDefaut() {
        // Act
        Optional<Integer> seuil = lecture.traiter(new LireSeuilNosocomialRequete(locataire));

        // Assert
        assertThat(seuil).isEmpty();
    }

    @Test
    void doitConserverLeSeuilFixe() {
        // Act
        definition.traiter(new DefinirSeuilNosocomialCommande(locataire, Optional.of(72)));

        // Assert
        assertThat(lecture.traiter(new LireSeuilNosocomialRequete(locataire))).contains(72);
    }

    @ParameterizedTest
    @CsvSource({"2026-11-01T00:00, NOSOCOMIALE", "2026-11-04T12:00, COMMUNAUTAIRE"})
    void doitQualifierUneDeclarationDApresLeSejourEnCours(LocalDateTime admisLe, AcquisitionCas attendue) {
        // Arrange
        definition.traiter(new DefinirSeuilNosocomialCommande(locataire, Optional.of(48)));
        sejours.sejourDe(patient, UUID.randomUUID(), admisLe);
        Optional<SejourRefVue> sejour = acquisition.sejourEnCours(locataire, patient, DEBUT);

        // Act
        AcquisitionCas qualifiee = acquisition.pourResultat(locataire, sejour, DEBUT.atStartOfDay());

        // Assert
        assertThat(qualifiee).isEqualTo(attendue);
    }

    @Test
    void doitIgnorerUnSejourAdmisApresLeDebutDeLaDeclaration() {
        // Arrange
        definition.traiter(new DefinirSeuilNosocomialCommande(locataire, Optional.of(48)));
        sejours.sejourDe(patient, UUID.randomUUID(), DEBUT.plusDays(1).atStartOfDay());

        // Act
        Optional<SejourRefVue> sejour = acquisition.sejourEnCours(locataire, patient, DEBUT);

        // Assert
        assertThat(sejour).isEmpty();
    }

    @Test
    void doitLaisserIndetermineeSansSeuil() {
        // Arrange
        sejours.sejourDe(patient, UUID.randomUUID(), DEBUT.minusDays(10).atStartOfDay());
        Optional<SejourRefVue> sejour = acquisition.sejourEnCours(locataire, patient, DEBUT);

        // Act
        AcquisitionCas qualifiee = acquisition.pourResultat(locataire, sejour, DEBUT.atStartOfDay());

        // Assert
        assertThat(qualifiee).isEqualTo(AcquisitionCas.INDETERMINEE);
    }

    @Test
    void doitQualifierUnResultatSansSejourCommeCommunautaire() {
        // Arrange
        definition.traiter(new DefinirSeuilNosocomialCommande(locataire, Optional.of(48)));

        // Act
        AcquisitionCas qualifiee = acquisition.pourResultat(locataire, Optional.empty(), DEBUT.atStartOfDay());

        // Assert
        assertThat(qualifiee).isEqualTo(AcquisitionCas.COMMUNAUTAIRE);
    }
}
