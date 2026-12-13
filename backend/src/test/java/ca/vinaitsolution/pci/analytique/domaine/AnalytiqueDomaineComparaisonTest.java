package ca.vinaitsolution.pci.analytique.domaine;

import ca.vinaitsolution.pci.analytique.domaine.valeur.ModeComparaison;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Periode;
import ca.vinaitsolution.pci.analytique.domaine.valeur.SerieComparee;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Comparaison de courbes (ST-35, R-1 à R-4) : année précédente de même durée, planification des séries par mode. */
class AnalytiqueDomaineComparaisonTest {

    private static final Periode MARS = new Periode(LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-31"));
    private static final UUID HULL = UUID.randomUUID();
    private static final UUID GATINEAU = UUID.randomUUID();

    @ParameterizedTest(name = "{0} – {1} → {2} – {3}")
    @CsvSource({
            "2026-03-01, 2026-03-31, 2025-03-01, 2025-03-31",
            "2024-02-29, 2024-03-06, 2023-02-28, 2023-03-06",
            "2025-02-28, 2026-02-28, 2024-02-28, 2025-02-27",
            "2025-03-01, 2025-03-01, 2024-03-01, 2024-03-01"})
    void doitReculerLeDebutDUnAnEnGardantLeNombreDeJours(LocalDate debut, LocalDate fin, LocalDate debutAttendu, LocalDate finAttendue) {
        // Arrange
        Periode periode = new Periode(debut, fin);

        // Act
        Periode precedente = periode.anneePrecedente();

        // Assert
        assertThat(precedente).isEqualTo(new Periode(debutAttendu, finAttendue));
        assertThat(ChronoUnit.DAYS.between(precedente.debut(), precedente.fin())).isEqualTo(ChronoUnit.DAYS.between(debut, fin));
    }

    @Test
    void doitPlanifierLaCourbeEtSonAnneePrecedenteSurLInstallationDemandee() {
        // Act
        List<SerieComparee> series = ModeComparaison.ANNEE_PRECEDENTE.planifier(MARS, List.of(HULL, HULL));

        // Assert
        assertThat(series).containsExactly(new SerieComparee(Optional.of(HULL), MARS),
                new SerieComparee(Optional.of(HULL), new Periode(LocalDate.parse("2025-03-01"), LocalDate.parse("2025-03-31"))));
    }

    @Test
    void doitPlanifierLAnneePrecedenteSurToutLaPorteeSansInstallation() {
        // Act
        List<SerieComparee> series = ModeComparaison.ANNEE_PRECEDENTE.planifier(MARS, List.of());

        // Assert
        assertThat(series).extracting(SerieComparee::installation).containsExactly(Optional.empty(), Optional.empty());
    }

    @Test
    void doitRefuserPlusieursInstallationsPourLAnneePrecedente() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> ModeComparaison.ANNEE_PRECEDENTE.planifier(MARS, List.of(HULL, GATINEAU)))
                .extracting(ValidationEchouee::erreurs)
                .isEqualTo(List.of(new ErreurChamp("installationId", "analytique.comparaison.installation-unique")));
    }

    @Test
    void doitPlanifierUneCourbeParInstallationDistincteDansLOrdreDeLaDemande() {
        // Act
        List<SerieComparee> series = ModeComparaison.INSTALLATIONS.planifier(MARS, List.of(GATINEAU, HULL, GATINEAU));

        // Assert
        assertThat(series).containsExactly(new SerieComparee(Optional.of(GATINEAU), MARS), new SerieComparee(Optional.of(HULL), MARS));
    }

    @ParameterizedTest(name = "{0} installation(s)")
    @ValueSource(ints = {0, 1, 51})
    void doitExigerDeDeuxACinquanteInstallations(int nombre) {
        // Arrange
        List<UUID> installations = Stream.generate(UUID::randomUUID).limit(nombre).toList();

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> ModeComparaison.INSTALLATIONS.planifier(MARS, installations))
                .extracting(ValidationEchouee::erreurs)
                .isEqualTo(List.of(new ErreurChamp("installationId", "analytique.comparaison.installations-nombre")));
    }

    @Test
    /** ST-72, CA-1 (réponse E-133) : tous les hôpitaux d'une région se comparent, jusqu'à la borne de ressource. */
    void doitAccepterCinquanteInstallations() {
        // Arrange
        List<UUID> installations = Collections.nCopies(ModeComparaison.INSTALLATIONS_MAXIMUM, 0).stream().map(rang -> UUID.randomUUID())
                .toList();

        // Act
        List<SerieComparee> series = ModeComparaison.INSTALLATIONS.planifier(MARS, installations);

        // Assert
        assertThat(series).hasSize(50);
    }

    @Test
    void doitReconnaitreLesModesParLeurNom() {
        // Act
        List<Optional<ModeComparaison>> modes = Stream.of("ANNEE_PRECEDENTE", "INSTALLATIONS", "PROGRAMME").map(ModeComparaison::parNom)
                .toList();

        // Assert
        assertThat(modes).containsExactly(Optional.of(ModeComparaison.ANNEE_PRECEDENTE), Optional.of(ModeComparaison.INSTALLATIONS),
                Optional.empty());
    }

    @Test
    void doitExigerUneInstallationFacultative() {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new SerieComparee(null, MARS));
    }

    @Test
    void doitExigerUnePeriode() {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new SerieComparee(Optional.empty(), null));
    }
}
