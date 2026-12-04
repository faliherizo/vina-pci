package ca.vinaitsolution.pci.analytique.application;

import ca.vinaitsolution.pci.analytique.application.requete.ComparerCourbesRequete;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.ComparerCourbesGestionnaire;
import ca.vinaitsolution.pci.analytique.application.vue.ComparaisonCourbesVue;
import ca.vinaitsolution.pci.analytique.application.vue.CourbeVue;
import ca.vinaitsolution.pci.analytique.domaine.exception.InstallationIntrouvable;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Comparaison de courbes (ST-35, R-1, R-4 à R-6) : année précédente alignée par rang, installations de la portée, refus. */
class ComparaisonCourbesTest {

    private static final Optional<LocalDate> DEBUT = Optional.of(LocalDate.parse("2026-03-01"));
    private static final Optional<LocalDate> FIN = Optional.of(LocalDate.parse("2026-03-14"));

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final MontageAnalytique montage = new MontageAnalytique();
    private final ComparerCourbesGestionnaire comparaison = new ComparerCourbesGestionnaire(montage.voisins, montage.porteeAnalytique());
    private final UUID gatineau = UUID.randomUUID();

    @Test
    void doitSuperposerLaCourbeHebdomadaireDeLAnneePrecedenteAligneeParRang() {
        // Arrange
        cas("2026-03-01", montage.hull);
        cas("2026-03-09", montage.hull);
        cas("2025-03-02", montage.hull);
        cas("2025-03-03", montage.hull);
        cas("2025-03-03", gatineau);

        // Act
        ComparaisonCourbesVue vue = comparaison.traiter(requete("ANNEE_PRECEDENTE", List.of(montage.hull), Optional.of("SEMAINE"))).orElseThrow();

        // Assert
        assertThat(vue.mode()).isEqualTo("ANNEE_PRECEDENTE");
        assertThat(vue.granularite()).isEqualTo("SEMAINE");
        assertThat(vue.programmeId()).isEqualTo(montage.programme);
        assertThat(vue.series()).containsExactly(
                new ComparaisonCourbesVue.Serie(Optional.of(montage.hull), LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-14"),
                        List.of(point("2026-03-01", 1), point("2026-03-08", 1))),
                new ComparaisonCourbesVue.Serie(Optional.of(montage.hull), LocalDate.parse("2025-03-01"), LocalDate.parse("2025-03-14"),
                        List.of(point("2025-03-01", 2), point("2025-03-08", 0))));
    }

    @Test
    void doitTracerUneCourbeQuotidienneParInstallationSurLaMemePeriode() {
        // Arrange
        cas("2026-03-02", montage.hull);
        cas("2026-03-02", gatineau);
        cas("2026-03-03", gatineau);

        // Act
        ComparaisonCourbesVue vue = comparaison.traiter(requete("INSTALLATIONS", List.of(gatineau, montage.hull), Optional.empty())).orElseThrow();

        // Assert
        assertThat(vue.granularite()).isEqualTo("JOUR");
        assertThat(vue.series()).extracting(ComparaisonCourbesVue.Serie::installationId)
                .containsExactly(Optional.of(gatineau), Optional.of(montage.hull));
        assertThat(vue.series()).allSatisfy(serie -> assertThat(serie.points()).hasSize(14));
        assertThat(vue.series().get(0).points().subList(1, 3)).containsExactly(point("2026-03-02", 1), point("2026-03-03", 1));
        assertThat(vue.series().get(1).points().get(1)).isEqualTo(point("2026-03-02", 1));
    }

    @Test
    void doitRefuserUneInstallationHorsPorteeAvantToutLecture() {
        // Arrange
        montage.portee.lecture(Set.of(montage.hull));

        // Act & Assert
        assertThatExceptionOfType(InstallationIntrouvable.class)
                .isThrownBy(() -> comparaison.traiter(requete("INSTALLATIONS", List.of(montage.hull, gatineau), Optional.empty())));
    }

    @Test
    void doitNePasLireQuandUneInstallationEstHorsPortee() {
        // Arrange
        montage.portee.lecture(Set.of(montage.hull));

        // Act
        Optional<InstallationIntrouvable> refus = refus(requete("INSTALLATIONS", List.of(montage.hull, gatineau), Optional.empty()));

        // Assert
        assertThat(refus).isPresent();
        assertThat(montage.voisins.filtres()).isEmpty();
    }

    @Test
    void doitRendreDesSeriesNullesSansLectureQuandLaPorteeEstVide() {
        // Arrange
        montage.portee.lecture(Set.of());
        cas("2026-03-02", montage.hull);

        // Act
        ComparaisonCourbesVue vue = comparaison.traiter(requete("ANNEE_PRECEDENTE", List.of(), Optional.empty())).orElseThrow();

        // Assert
        assertThat(vue.series()).hasSize(2).allSatisfy(serie -> {
            assertThat(serie.installationId()).isEmpty();
            assertThat(serie.points()).extracting(CourbeVue.Point::cas).containsOnly(0L);
        });
        assertThat(montage.voisins.filtres()).isEmpty();
    }

    @Test
    void doitLireToutLaPorteeDeLecturePourLAnneePrecedenteSansInstallation() {
        // Arrange
        montage.portee.lecture(Set.of(montage.hull, gatineau));

        // Act
        comparaison.traiter(requete("ANNEE_PRECEDENTE", List.of(), Optional.empty()));

        // Assert
        assertThat(montage.voisins.filtres()).hasSize(2).allSatisfy(filtre ->
                assertThat(filtre.installations()).contains(Set.of(montage.hull, gatineau)));
    }

    @Test
    void doitExigerUnModeConnu() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> comparaison.traiter(requete("PROGRAMME", List.of(),
                        Optional.empty())))
                .extracting(ValidationEchouee::erreurs).isEqualTo(List.of(new ErreurChamp("mode", "analytique.comparaison.mode-inconnu")));
    }

    @Test
    void doitExigerUnMode() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> comparaison.traiter(new ComparerCourbesRequete(locataire,
                        Optional.of(montage.programme), Optional.empty(), List.of(), DEBUT, FIN, Optional.empty())))
                .extracting(ValidationEchouee::erreurs).isEqualTo(List.of(new ErreurChamp("mode", "analytique.comparaison.mode-inconnu")));
    }

    @Test
    void doitExigerLeProgramme() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> comparaison.traiter(new ComparerCourbesRequete(locataire,
                        Optional.empty(), Optional.of("INSTALLATIONS"), List.of(), DEBUT, FIN, Optional.empty())))
                .extracting(ValidationEchouee::erreurs)
                .isEqualTo(List.of(new ErreurChamp("programmeId", "analytique.courbe.programme-requis")));
    }

    @Test
    void doitRefuserUneGranulariteInconnue() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> comparaison.traiter(requete("ANNEE_PRECEDENTE", List.of(),
                        Optional.of("MOIS"))))
                .extracting(ValidationEchouee::erreurs)
                .isEqualTo(List.of(new ErreurChamp("granularite", "analytique.courbe.granularite-inconnue")));
    }

    private Optional<InstallationIntrouvable> refus(ComparerCourbesRequete requete) {
        try {
            comparaison.traiter(requete);
            return Optional.empty();
        } catch (InstallationIntrouvable exception) {
            return Optional.of(exception);
        }
    }

    private ComparerCourbesRequete requete(String mode, List<UUID> installations, Optional<String> granularite) {
        return new ComparerCourbesRequete(locataire, Optional.of(montage.programme), Optional.of(mode), installations, DEBUT, FIN,
                granularite);
    }

    private static CourbeVue.Point point(String debut, long cas) {
        return new CourbeVue.Point(LocalDate.parse(debut), cas);
    }

    private void cas(String debut, UUID installation) {
        montage.voisins.cas(new CasListeVue(UUID.randomUUID(), UUID.randomUUID(), Optional.of(installation), LocalDate.parse(debut),
                Optional.empty()));
    }
}
