package ca.vinaitsolution.pci.precaution.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.application.port.StatutPrecautions;
import ca.vinaitsolution.pci.precaution.domaine.entite.Precaution;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Levee;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat du port publié {@link StatutPrecautions} (ST-51, R-4) : une précaution est en vigueur un jour si elle a débuté au plus
 * tard ce jour et n'a pas été levée avant lui ; patient et tenant comptent. Exécuté contre la doublure en mémoire et contre
 * l'adaptateur JPA sur PostgreSQL (LSP).
 */
public interface StatutPrecautionsContrat {

    LocalDate JOUR = PrecautionFabrique.DEBUT.toLocalDate();

    PrecautionRepository precautions();

    StatutPrecautions statut();

    private static Precaution precaution(LocataireId locataire, PatientRef patient) {
        return PrecautionFabrique.precaution(locataire, patient, new InstallationRef(UUID.randomUUID()));
    }

    /** Patient d'un tenant neuf, sous une précaution débutée {@link #JOUR}, levée à l'instant donné s'il y en a un. */
    private Cible sousPrecaution(Optional<LocalDateTime> levee) {
        Cible cible = new Cible(new LocataireId(UUID.randomUUID()), new PatientRef(UUID.randomUUID()));
        Precaution precaution = precaution(cible.locataire(), cible.patient());
        levee.ifPresent(moment -> precaution.lever(new Levee(moment, PrecautionFabrique.NEGATIVATION)));
        precautions().ajouter(precaution);
        return cible;
    }

    private boolean estSous(Cible cible, LocalDate jour) {
        return statut().estSousPrecautionsLe(cible.locataire(), cible.patient().valeur().toString(), jour);
    }

    record Cible(LocataireId locataire, PatientRef patient) {
    }

    @Test
    default void doitReconnaitreUnePrecautionNonLeveeLesJoursSuivants() {
        // Arrange
        Cible cible = sousPrecaution(Optional.empty());

        // Act
        boolean estSous = estSous(cible, JOUR.plusDays(3));

        // Assert
        assertThat(estSous).isTrue();
    }

    @Test
    default void doitCompterLeJourDuDebut() {
        // Arrange
        Cible cible = sousPrecaution(Optional.empty());

        // Act
        boolean estSous = estSous(cible, JOUR);

        // Assert
        assertThat(estSous).isTrue();
    }

    @Test
    default void doitCompterLaJourneeDeLaLevee() {
        // Arrange
        Cible cible = sousPrecaution(Optional.of(JOUR.plusDays(2).atTime(10, 0)));

        // Act
        boolean estSous = estSous(cible, JOUR.plusDays(2));

        // Assert
        assertThat(estSous).isTrue();
    }

    @Test
    default void doitIgnorerLaPrecautionLeveeLesJoursSuivants() {
        // Arrange
        Cible cible = sousPrecaution(Optional.of(JOUR.plusDays(2).atTime(10, 0)));

        // Act
        boolean estSous = estSous(cible, JOUR.plusDays(3));

        // Assert
        assertThat(estSous).isFalse();
    }

    @Test
    default void doitIgnorerUnePrecautionFuture() {
        // Arrange
        Cible cible = sousPrecaution(Optional.empty());

        // Act
        boolean estSous = estSous(cible, JOUR.minusDays(1));

        // Assert
        assertThat(estSous).isFalse();
    }

    @Test
    default void doitIgnorerLaPrecautionDUnAutrePatient() {
        // Arrange
        Cible cible = sousPrecaution(Optional.empty());

        // Act
        boolean estSous = estSous(new Cible(cible.locataire(), new PatientRef(UUID.randomUUID())), JOUR);

        // Assert
        assertThat(estSous).isFalse();
    }

    @Test
    default void doitIgnorerLaPrecautionDUnAutreTenant() {
        // Arrange
        Cible cible = sousPrecaution(Optional.empty());

        // Act
        boolean estSous = estSous(new Cible(new LocataireId(UUID.randomUUID()), cible.patient()), JOUR);

        // Assert
        assertThat(estSous).isFalse();
    }
}
