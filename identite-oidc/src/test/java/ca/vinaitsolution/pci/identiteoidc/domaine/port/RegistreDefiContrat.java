package ca.vinaitsolution.pci.identiteoidc.domaine.port;

import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.DefiAntiRobot;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat du port {@link RegistreDefi}, exécuté contre la doublure en mémoire et contre l'adaptateur des notes de session. */
public abstract class RegistreDefiContrat {

    private static final DefiAntiRobot PREMIER = new DefiAntiRobot("0101", "aa11", 100_000, Instant.parse("2026-12-07T15:10:00.123Z"));
    private static final DefiAntiRobot SECOND = new DefiAntiRobot("0202", "bb22", 2_000, Instant.parse("2026-12-07T15:20:00Z"));

    protected abstract RegistreDefi registre();

    @Test
    void doitRendreLeDefiConserveAvecChacunDeSesAttributs() {
        // Arrange
        RegistreDefi registre = registre();
        registre.conserver(PREMIER);

        // Act
        Optional<DefiAntiRobot> retire = registre.retirer();

        // Assert
        assertThat(retire).contains(PREMIER);
    }

    @Test
    void doitNeRendreLeDefiQuUneSeuleFois() {
        // Arrange
        RegistreDefi registre = registre();
        registre.conserver(PREMIER);
        registre.retirer();

        // Act
        Optional<DefiAntiRobot> second = registre.retirer();

        // Assert
        assertThat(second).isEmpty();
    }

    @Test
    void doitRemplacerLeDefiPrecedent() {
        // Arrange
        RegistreDefi registre = registre();
        registre.conserver(PREMIER);
        registre.conserver(SECOND);

        // Act
        Optional<DefiAntiRobot> retire = registre.retirer();

        // Assert
        assertThat(retire).contains(SECOND);
    }

    @Test
    void doitNeRienRendreSansDefiConserve() {
        // Arrange
        RegistreDefi registre = registre();

        // Act
        Optional<DefiAntiRobot> retire = registre.retirer();

        // Assert
        assertThat(retire).isEmpty();
    }
}
