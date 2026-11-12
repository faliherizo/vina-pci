package ca.vinaitsolution.pci.evenement.domaine;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.domaine.entite.EvenementPatient;
import ca.vinaitsolution.pci.evenement.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.evenement.domaine.valeur.EvenementId;
import ca.vinaitsolution.pci.evenement.domaine.valeur.FormulaireRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.PermissionEvenement;
import ca.vinaitsolution.pci.evenement.domaine.valeur.Signature;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Événement de la fiche (MT-06 b, règle 4) : immuable, rattaché à une version publiée. */
class EvenementDomaineTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final EvenementPatient.Contexte CONTEXTE = new EvenementPatient.Contexte(new PatientRef(UUID.randomUUID()),
            new FormulaireRef(UUID.randomUUID(), 1), new InstallationRef(UUID.randomUUID()), LocalDateTime.parse("2026-11-10T08:00"));
    private static final Signature SIGNATURE = new Signature(new Acteur("c"), Instant.parse("2026-11-12T13:00:00Z"));

    @Test
    void doitFigerLesValeurs() {
        // Arrange
        Map<String, String> valeurs = new HashMap<>(Map.of("note", "A"));

        // Act
        EvenementPatient evenement = new EvenementPatient(new EvenementId(UUID.randomUUID()), LOCATAIRE, CONTEXTE, valeurs, SIGNATURE);

        // Assert
        assertThat(evenement.valeurs()).containsEntry("note", "A").isNotSameAs(valeurs).isUnmodifiable();
        assertThat(List.of(PermissionEvenement.LIRE.code(), PermissionEvenement.SAISIR.code(), new PatientInconnu().code()))
                .containsExactly("evenement.lire", "evenement.saisir", "evenement.patient.introuvable");
    }

    @Test
    void doitRefuserUneVersionNulle() {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new FormulaireRef(UUID.randomUUID(), 0));
    }

    @ParameterizedTest(name = "{index}")
    @MethodSource("nullites")
    void doitRefuserUneDonneeAbsente(ThrowingCallable construction) {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(construction);
    }

    static Stream<ThrowingCallable> nullites() {
        EvenementId id = new EvenementId(UUID.randomUUID());
        PatientRef patient = CONTEXTE.patient();
        FormulaireRef formulaire = CONTEXTE.formulaire();
        InstallationRef installation = CONTEXTE.installation();
        LocalDateTime moment = CONTEXTE.moment();
        return Stream.of(
                () -> new EvenementId(null), () -> new PatientRef(null), () -> new InstallationRef(null), () -> new FormulaireRef(null, 1),
                () -> new Signature(null, Instant.now()), () -> new Signature(new Acteur("c"), null),
                () -> new EvenementPatient.Contexte(null, formulaire, installation, moment),
                () -> new EvenementPatient.Contexte(patient, null, installation, moment),
                () -> new EvenementPatient.Contexte(patient, formulaire, null, moment),
                () -> new EvenementPatient.Contexte(patient, formulaire, installation, null),
                () -> new EvenementPatient(null, LOCATAIRE, CONTEXTE, Map.of(), SIGNATURE),
                () -> new EvenementPatient(id, null, CONTEXTE, Map.of(), SIGNATURE),
                () -> new EvenementPatient(id, LOCATAIRE, null, Map.of(), SIGNATURE),
                () -> new EvenementPatient(id, LOCATAIRE, CONTEXTE, Map.of(), null));
    }
}
