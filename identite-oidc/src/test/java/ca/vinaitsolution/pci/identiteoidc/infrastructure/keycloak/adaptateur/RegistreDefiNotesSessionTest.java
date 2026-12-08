package ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur;

import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.DefiAntiRobot;
import ca.vinaitsolution.pci.identiteoidc.domaine.port.RegistreDefi;
import ca.vinaitsolution.pci.identiteoidc.domaine.port.RegistreDefiContrat;
import ca.vinaitsolution.pci.identiteoidc.doublure.SessionAuthentificationEnMemoire;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.keycloak.sessions.AuthenticationSessionModel;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class RegistreDefiNotesSessionTest extends RegistreDefiContrat {

    private final AuthenticationSessionModel session = SessionAuthentificationEnMemoire.creer();

    @Override
    protected RegistreDefi registre() {
        return new RegistreDefiNotesSession(session);
    }

    @Test
    void doitConserverLeDefiSansNombreSecretDansLesNotesDeLaSession() {
        // Arrange
        RegistreDefi registre = registre();

        // Act
        registre.conserver(new DefiAntiRobot("0101", "aa11", 100_000, Instant.ofEpochMilli(1_765_119_000_123L)));

        // Assert
        assertThat(session.getAuthNote(RegistreDefiNotesSession.NOTE_SEL)).isEqualTo("0101");
        assertThat(session.getAuthNote(RegistreDefiNotesSession.NOTE_EMPREINTE)).isEqualTo("aa11");
        assertThat(session.getAuthNote(RegistreDefiNotesSession.NOTE_BORNE)).isEqualTo("100000");
        assertThat(session.getAuthNote(RegistreDefiNotesSession.NOTE_ECHEANCE)).isEqualTo("1765119000123");
    }

    @ParameterizedTest
    @ValueSource(strings = {RegistreDefiNotesSession.NOTE_SEL, RegistreDefiNotesSession.NOTE_EMPREINTE,
        RegistreDefiNotesSession.NOTE_BORNE, RegistreDefiNotesSession.NOTE_ECHEANCE})
    void doitTenirPourAbsentUnDefiIncompletEtEnEffacerLeReste(String noteManquante) {
        // Arrange
        RegistreDefi registre = registre();
        registre.conserver(new DefiAntiRobot("0101", "aa11", 100_000, Instant.ofEpochMilli(1L)));
        session.removeAuthNote(noteManquante);

        // Act
        Optional<DefiAntiRobot> retire = registre.retirer();

        // Assert
        assertThat(retire).isEmpty();
        assertThat(session.getAuthNote(RegistreDefiNotesSession.NOTE_SEL)).isNull();
        assertThat(session.getAuthNote(RegistreDefiNotesSession.NOTE_ECHEANCE)).isNull();
    }

    @ParameterizedTest
    @CsvSource({"pci.defi-anti-robot.borne, beaucoup", "pci.defi-anti-robot.borne, 0", "pci.defi-anti-robot.echeance, demain",
        "pci.defi-anti-robot.sel, ' '"})
    void doitTenirPourAbsentUnDefiDontUneNoteEstAlteree(String note, String valeurAlteree) {
        // Arrange
        RegistreDefi registre = registre();
        registre.conserver(new DefiAntiRobot("0101", "aa11", 100_000, Instant.ofEpochMilli(1L)));
        session.setAuthNote(note, valeurAlteree);

        // Act
        Optional<DefiAntiRobot> retire = registre.retirer();

        // Assert
        assertThat(retire).isEmpty();
        assertThat(session.getAuthNote(note)).isNull();
    }

    @Test
    void doitExigerUneSession() {
        // Arrange
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new RegistreDefiNotesSession(null));
    }
}
