package ca.vinaitsolution.pci.alerte.domaine;

import ca.vinaitsolution.pci.alerte.domaine.service.RegroupementContacts;
import ca.vinaitsolution.pci.alerte.domaine.valeur.Contact;
import ca.vinaitsolution.pci.alerte.domaine.valeur.Exposition;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Expositions et contacts d'un patient index (ST-17, règle 2). */
class ContactsDomaineTest {

    private static final LocalDateTime MATIN = LocalDateTime.parse("2026-11-02T08:00");
    private static final UUID INSTALLATION = UUID.randomUUID();
    private static final UUID UNITE = UUID.randomUUID();
    private static final PatientRef PREMIER = new PatientRef(UUID.fromString("00000000-0000-4000-8000-000000000001"));
    private static final PatientRef SECOND = new PatientRef(UUID.fromString("00000000-0000-4000-8000-000000000002"));

    @Test
    void doitMesurerUneExpositionEnMinutes() {
        // Arrange
        Exposition exposition = exposition(PREMIER, 0, 90);

        // Act
        long minutes = exposition.minutes();

        // Assert
        assertThat(minutes).isEqualTo(90);
    }

    @Test
    void doitRefuserUneExpositionTermineeAvantSonDebut() {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new Exposition(PREMIER, INSTALLATION, UNITE, MATIN, MATIN.minusMinutes(1)));
    }

    static Stream<ThrowingCallable> expositionsIncompletes() {
        return Stream.of(
                () -> new Exposition(null, INSTALLATION, UNITE, MATIN, MATIN),
                () -> new Exposition(PREMIER, null, UNITE, MATIN, MATIN),
                () -> new Exposition(PREMIER, INSTALLATION, null, MATIN, MATIN),
                () -> new Exposition(PREMIER, INSTALLATION, UNITE, null, MATIN),
                () -> new Exposition(PREMIER, INSTALLATION, UNITE, MATIN, null),
                () -> new Contact(null, List.of()));
    }

    @ParameterizedTest
    @MethodSource("expositionsIncompletes")
    void doitExigerChaqueElement(ThrowingCallable creation) {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(creation);
    }

    @Test
    void doitFigerLesExpositionsDUnContact() {
        // Arrange
        List<Exposition> expositions = new ArrayList<>(List.of(exposition(PREMIER, 0, 30)));
        Contact contact = new Contact(PREMIER, expositions);

        // Act
        expositions.add(exposition(PREMIER, 60, 90));

        // Assert
        assertThat(contact.expositions()).hasSize(1);
    }

    @Test
    void doitCumulerLesExpositionsDUnMemePatientDansLOrdreChronologique() {
        // Arrange
        List<Exposition> expositions = List.of(exposition(PREMIER, 120, 150), exposition(PREMIER, 0, 60));

        // Act
        List<Contact> contacts = RegroupementContacts.regrouper(expositions, 0);

        // Assert
        assertThat(contacts).singleElement().satisfies(contact -> {
            assertThat(contact.minutes()).isEqualTo(90);
            assertThat(contact.expositions()).extracting(Exposition::debut).containsExactly(MATIN, MATIN.plusMinutes(120));
        });
    }

    @Test
    void doitExclureLesContactsPlusBrefsQueLaDureeMinimale() {
        // Arrange
        List<Exposition> expositions = List.of(exposition(PREMIER, 0, 29), exposition(SECOND, 0, 30));

        // Act
        List<Contact> contacts = RegroupementContacts.regrouper(expositions, 30);

        // Assert
        assertThat(contacts).extracting(Contact::patient).containsExactly(SECOND);
    }

    @Test
    void doitPlacerLePlusExposeEnPremier() {
        // Arrange
        List<Exposition> expositions = List.of(exposition(PREMIER, 0, 10), exposition(SECOND, 0, 20));

        // Act
        List<Contact> contacts = RegroupementContacts.regrouper(expositions, 0);

        // Assert
        assertThat(contacts).extracting(Contact::patient).containsExactly(SECOND, PREMIER);
    }

    @Test
    void doitDepartagerLesDureesEgalesParIdentifiant() {
        // Arrange
        List<Exposition> expositions = List.of(exposition(SECOND, 0, 10), exposition(PREMIER, 0, 10));

        // Act
        List<Contact> contacts = RegroupementContacts.regrouper(expositions, 0);

        // Assert
        assertThat(contacts).extracting(Contact::patient).containsExactly(PREMIER, SECOND);
    }

    private static Exposition exposition(PatientRef patient, int debut, int fin) {
        return new Exposition(patient, INSTALLATION, UNITE, MATIN.plusMinutes(debut), MATIN.plusMinutes(fin));
    }
}
