package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.PresenceSejours;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteSejour;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NumeroVisite;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.SejourId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Patients-jours d'une installation (ST-03 bis, règle 4, CA-3 ; ST-70 d), exécutés contre chaque moteur : jour d'admission compté,
 * jour de sortie non compté, séjour borné à la période, autre installation et autre tenant exclus.
 */
public interface PresenceSejoursContrat {

    LocalDate PREMIER_MARS = LocalDate.parse("2026-03-01");
    LocalDate TRENTE_ET_UN_MARS = LocalDate.parse("2026-03-31");

    SejourRepository sejours();

    PresenceSejours presence();

    @Test
    default void doitCompterLesPatientsJoursDeLInstallationSurLaPeriode() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        InstallationRef hull = new InstallationRef(UUID.randomUUID());
        sejour(locataire, hull, "2026-03-10T09:00", Optional.of("2026-03-13T07:00"));
        sejour(locataire, hull, "2026-02-27T10:00", Optional.of("2026-03-02T10:00"));
        sejour(locataire, hull, "2026-03-30T22:00", Optional.empty());
        sejour(locataire, hull, "2026-02-01T10:00", Optional.of("2026-02-10T10:00"));
        sejour(locataire, new InstallationRef(UUID.randomUUID()), "2026-03-10T09:00", Optional.empty());

        // Act
        long patientsJours = presence().patientsJours(locataire, hull.valeur().toString(), PREMIER_MARS, TRENTE_ET_UN_MARS);

        // Assert
        assertThat(patientsJours).isEqualTo(3 + 1 + 2);
    }

    @Test
    default void doitBornerAuxJoursDeLaPeriodeUnSejourQuiLaDebordeEtIgnorerUneSortieLeJourMeme() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        InstallationRef hull = new InstallationRef(UUID.randomUUID());
        sejour(locataire, hull, "2026-02-15T08:00", Optional.of("2026-04-10T08:00"));
        sejour(locataire, hull, "2026-03-05T08:00", Optional.of("2026-03-05T20:00"));

        // Act
        long patientsJours = presence().patientsJours(locataire, hull.valeur().toString(), PREMIER_MARS, TRENTE_ET_UN_MARS);

        // Assert
        assertThat(patientsJours).isEqualTo(31);
    }

    @Test
    default void doitRendreZeroPourUnAutreTenant() {
        // Arrange
        InstallationRef hull = new InstallationRef(UUID.randomUUID());
        sejour(new LocataireId(UUID.randomUUID()), hull, "2026-03-10T09:00", Optional.empty());

        // Act
        long patientsJours = presence().patientsJours(new LocataireId(UUID.randomUUID()), hull.valeur().toString(), PREMIER_MARS,
                TRENTE_ET_UN_MARS);

        // Assert
        assertThat(patientsJours).isZero();
    }

    private void sejour(LocataireId locataire, InstallationRef installation, String admission, Optional<String> sortie) {
        Sejour sejour = Sejour.admettre(new SejourId(UUID.randomUUID()), locataire, new ContexteSejour(new PatientRef(UUID.randomUUID()),
                installation, new NumeroVisite("V-" + UUID.randomUUID().toString().substring(0, 8))),
                new Mouvement(new UniteRef(UUID.randomUUID()), LocalDateTime.parse(admission), NatureMouvement.ADMISSION));
        sortie.map(LocalDateTime::parse).ifPresent(sejour::sortir);
        sejours().ajouter(sejour);
    }
}
