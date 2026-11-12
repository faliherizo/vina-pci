package ca.vinaitsolution.pci.exposition.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.entite.ParametresExposition;
import ca.vinaitsolution.pci.exposition.domaine.exception.ExpositionDejaRetiree;
import ca.vinaitsolution.pci.exposition.domaine.service.CalculDenominateurs;
import ca.vinaitsolution.pci.exposition.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Cumul;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Denombrements;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Denominateur;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ModeDenombrement;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Periode;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PermissionExposition;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionFabrique;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static ca.vinaitsolution.pci.exposition.doublure.ExpositionFabrique.INTERVENTION;
import static ca.vinaitsolution.pci.exposition.doublure.ExpositionFabrique.VENTILATEUR;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** Exposition, période, paramètres et dénominateurs (ST-03 bis, règles 1 à 4 ; CA-2, CA-3). */
class ExpositionDomaineTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final Periode MARS = new Periode(LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-31"));

    @ParameterizedTest
    @CsvSource(nullValues = "-", value = {"2026-03-10, 2026-03-13, 3", "2026-02-27, 2026-03-02, 1", "2026-03-30, -, 2",
        "2026-02-01, 2026-02-10, 0", "2026-03-15, 2026-03-15, 0", "2026-02-01, 2026-04-10, 31", "2026-04-01, -, 0"})
    void doitCompterLeJourDeDebutMaisPasLeJourDeFin(LocalDate depuis, LocalDate jusqua, long attendus) {
        // Act
        long jours = MARS.joursCouverts(depuis, Optional.ofNullable(jusqua));

        // Assert
        assertThat(jours).isEqualTo(attendus);
    }

    @ParameterizedTest
    @CsvSource({"2026-03-01, 2026-03-01, true", "2026-03-01, 2026-02-28, false", "2026-01-01, 2026-12-31, true",
        "2026-01-01, 2027-01-01, true", "2026-01-01, 2027-01-02, false"})
    void doitBornerLaPeriodeAUnAnAuPlus(LocalDate debut, LocalDate fin, boolean attendu) {
        // Act
        boolean estValide = Periode.estValide(debut, fin);

        // Assert
        assertThat(estValide).isEqualTo(attendu);
    }

    @ParameterizedTest
    @CsvSource({"2026-02-28, false", "2026-03-01, true", "2026-03-31, true", "2026-04-01, false"})
    void doitSavoirSiUnJourEstDansLaPeriode(LocalDate jour, boolean attendu) {
        // Act
        boolean estDedans = MARS.contient(jour);

        // Assert
        assertThat(estDedans).isEqualTo(attendu);
    }

    @Test
    void doitRefuserUnePeriodeInvalide() {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new Periode(LocalDate.parse("2026-03-02"), LocalDate.parse("2026-03-01")));
    }

    @Test
    void doitCompterLesJoursEtLeDebutDUneExpositionRetiree() {
        // Arrange
        Exposition exposition = ExpositionFabrique.exposition(LOCATAIRE, VENTILATEUR, LocalDateTime.parse("2026-03-10T09:00"));

        // Act
        exposition.retirer(ExpositionFabrique.retrait(LocalDateTime.parse("2026-03-13T07:00")));

        // Assert
        assertThat(exposition.joursDans(MARS)).isEqualTo(3);
        assertThat(exposition.commenceDans(MARS)).isTrue();
        assertThat(exposition.finLe()).contains(LocalDate.parse("2026-03-13"));
    }

    @Test
    void doitRefuserUnSecondRetrait() {
        // Arrange
        Exposition exposition = ExpositionFabrique.exposition(LOCATAIRE, VENTILATEUR, LocalDateTime.parse("2026-03-10T09:00"));
        exposition.retirer(ExpositionFabrique.retrait(LocalDateTime.parse("2026-03-13T07:00")));

        // Act & Assert
        assertThatExceptionOfType(ExpositionDejaRetiree.class)
                .isThrownBy(() -> exposition.retirer(ExpositionFabrique.retrait(LocalDateTime.parse("2026-03-14T07:00"))))
                .extracting(ExpositionDejaRetiree::code).isEqualTo("exposition.deja-retiree");
    }

    @Test
    void doitRefuserUneFinAnterieureAuDebut() {
        // Arrange
        Exposition exposition = ExpositionFabrique.exposition(LOCATAIRE, VENTILATEUR, LocalDateTime.parse("2026-03-10T09:00"));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> exposition.retirer(ExpositionFabrique.retrait(LocalDateTime.parse("2026-03-10T08:59"))))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting("champ").containsExactly("fin"));
    }

    @Test
    void doitCalculerChaqueTypeSelonSonMode() {
        // Arrange
        ValeurRef sonde = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000007a3"));
        Denombrements denombrements = new Denombrements(Map.of(VENTILATEUR, ModeDenombrement.JOURS, INTERVENTION,
                ModeDenombrement.EVENEMENTS, sonde, ModeDenombrement.JOURS));

        // Act
        List<Denominateur> denominateurs = CalculDenominateurs.calculer(denombrements, List.of(new Cumul(VENTILATEUR, 6, 2),
                new Cumul(INTERVENTION, 0, 1)));

        // Assert
        assertThat(denominateurs).containsExactly(new Denominateur(VENTILATEUR, ModeDenombrement.JOURS, 6),
                new Denominateur(INTERVENTION, ModeDenombrement.EVENEMENTS, 1), new Denominateur(sonde, ModeDenombrement.JOURS, 0));
    }

    @Test
    void doitConserverLesModesSiLeCatalogueEstInchange() {
        // Arrange
        Optional<CatalogueRef> catalogue = Optional.of(new CatalogueRef(UUID.randomUUID()));
        ParametresExposition parametres = ParametresExposition.initiaux(LOCATAIRE);
        parametres.designer(catalogue);
        parametres.definir(new Denombrements(Map.of(VENTILATEUR, ModeDenombrement.JOURS)));

        // Act
        parametres.designer(catalogue);

        // Assert
        assertThat(parametres.denombrements().modes()).hasSize(1);
        assertThat(parametres.locataire()).isEqualTo(LOCATAIRE);
    }

    @Test
    void doitEffacerLesModesQuandLeCatalogueChange() {
        // Arrange
        ParametresExposition parametres = ParametresExposition.initiaux(LOCATAIRE);
        parametres.definir(new Denombrements(Map.of(VENTILATEUR, ModeDenombrement.JOURS)));

        // Act
        parametres.designer(Optional.of(new CatalogueRef(UUID.randomUUID())));

        // Assert
        assertThat(parametres.denombrements()).isEqualTo(Denombrements.AUCUN);
    }

    @Test
    void doitBornerLesDenombrements() {
        // Arrange
        Map<ValeurRef, ModeDenombrement> trop = IntStream.rangeClosed(0, Denombrements.MAXIMUM).boxed()
                .collect(Collectors.toMap(rang -> new ValeurRef(UUID.randomUUID()), rang -> ModeDenombrement.JOURS));

        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new Denombrements(trop));
    }

    @Test
    void doitReconnaitreLesModesEtPublierLesPermissions() {
        // Act
        List<String> codes = Arrays.stream(PermissionExposition.values()).map(PermissionExposition::code).toList();

        // Assert
        assertThat(codes).containsExactly("exposition.lire", "exposition.gerer", "exposition.administrer");
        assertThat(ModeDenombrement.parNom("EVENEMENTS")).contains(ModeDenombrement.EVENEMENTS);
        assertThat(ModeDenombrement.parNom("HEURES")).isEmpty();
    }
}
