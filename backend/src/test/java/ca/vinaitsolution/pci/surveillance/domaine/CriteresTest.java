package ca.vinaitsolution.pci.surveillance.domaine;

import java.time.LocalDateTime;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ExpositionFait;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Critere;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Criteres;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.FaitsResultat;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.TypeCritere;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceFabrique;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Types de critère du code et leurs paramètres du tenant (ST-03, règles 1 et 6 ; CA-4, CA-5). */
class CriteresTest {

    private static final ValeurRef ERV = new ValeurRef(UUID.randomUUID());
    private static final ValeurRef URINE = new ValeurRef(UUID.randomUUID());
    private static final ValeurRef VENTILATEUR = new ValeurRef(UUID.randomUUID());

    @ParameterizedTest(name = "{0} h après l'admission → {1}")
    @CsvSource({"72, true", "48, true", "47, false", "24, false"})
    void doitAttribuerSelonLeDelaiDepuisLAdmission(long heures, boolean satisfait) {
        // Act
        boolean resultat = SurveillanceFabrique.sarmEnHemocultureApres48h().sontSatisfaits(SurveillanceFabrique.faits(heures));

        // Assert
        assertThat(resultat).isEqualTo(satisfait);
    }

    /** ST-03 bis, règle 5 : ventilation ≥ 48 h avant le prélèvement, en place ou retirée depuis au plus 24 h. */
    @ParameterizedTest(name = "début {0} h avant, retrait {1} h avant → {2}")
    @CsvSource(nullValues = "-", value = {"72, -, true", "48, -, true", "47, -, false", "72, 24, true", "72, 25, false", "72, 0, true"})
    void doitSatisfaireLExpositionSelonDureeEtRetrait(long debutAvant, Long retraitAvant, boolean attendu) {
        // Arrange
        LocalDateTime prelevement = SurveillanceFabrique.ADMISSION.plusDays(10);
        Critere.Exposition critere = new Critere.Exposition(Set.of(VENTILATEUR), 48, 24);
        FaitsResultat faits = faitsAvecExposition(prelevement, new ExpositionFait(VENTILATEUR, prelevement.minusHours(debutAvant),
                Optional.ofNullable(retraitAvant).map(prelevement::minusHours)));

        // Act
        boolean satisfait = critere.estSatisfait(faits);

        // Assert
        assertThat(satisfait).isEqualTo(attendu);
        assertThat(critere.type()).isEqualTo(TypeCritere.EXPOSITION);
    }

    @Test
    void doitIgnorerUneExpositionDUnAutreType() {
        // Arrange
        LocalDateTime prelevement = SurveillanceFabrique.ADMISSION.plusDays(10);
        FaitsResultat faits = faitsAvecExposition(prelevement, new ExpositionFait(new ValeurRef(UUID.randomUUID()),
                prelevement.minusDays(5), Optional.empty()));

        // Act
        boolean satisfait = new Critere.Exposition(Set.of(VENTILATEUR), 48, 24).estSatisfait(faits);

        // Assert
        assertThat(satisfait).isFalse();
    }

    @ParameterizedTest
    @CsvSource({"-1, 0", "8761, 0", "0, -1", "0, 8761"})
    void doitRefuserDesDelaisDExpositionHorsBornes(int minimum, int retrait) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new Critere.Exposition(Set.of(VENTILATEUR), minimum, retrait));
    }

    private static FaitsResultat faitsAvecExposition(LocalDateTime prelevement, ExpositionFait exposition) {
        return new FaitsResultat(new ResultatRef(UUID.randomUUID()), SurveillanceFabrique.HEMOCULTURE, Set.of(), prelevement,
                Optional.empty(), List.of(exposition));
    }

    @Test
    void doitNePasSatisfaireLeDelaiSansSejourConnu() {
        // Arrange
        FaitsResultat sansSejour = new FaitsResultat(new ResultatRef(UUID.randomUUID()), SurveillanceFabrique.HEMOCULTURE,
                Set.of(SurveillanceFabrique.SARM), SurveillanceFabrique.ADMISSION, Optional.empty(), List.of());

        // Act
        List<TypeCritere> satisfaits = SurveillanceFabrique.sarmEnHemocultureApres48h().satisfaits(sansSejour);

        // Assert
        assertThat(satisfaits).containsExactly(TypeCritere.ORGANISME, TypeCritere.SPECIMEN);
    }

    @Test
    void doitExigerUnOrganismeEtUnSpecimenListes() {
        // Arrange
        FaitsResultat autre = new FaitsResultat(new ResultatRef(UUID.randomUUID()), URINE, Set.of(ERV),
                SurveillanceFabrique.ADMISSION.plusDays(5), Optional.of(SurveillanceFabrique.ADMISSION), List.of());

        // Act
        List<TypeCritere> satisfaits = SurveillanceFabrique.sarmEnHemocultureApres48h().satisfaits(autre);

        // Assert
        assertThat(satisfaits).containsExactly(TypeCritere.DELAI_ADMISSION);
    }

    @Test
    void doitReconnaitreUnOrganismeParmiPlusieurs() {
        // Arrange
        Critere.Organisme critere = new Critere.Organisme(Set.of(ERV, SurveillanceFabrique.SARM));

        // Act
        boolean satisfait = critere.estSatisfait(SurveillanceFabrique.faits(1));

        // Assert
        assertThat(satisfait).isTrue();
        assertThat(critere.type()).isEqualTo(TypeCritere.ORGANISME);
    }

    @ParameterizedTest
    @ValueSource(strings = {"ORGANISME", "SPECIMEN", "DELAI_ADMISSION"})
    void doitTrouverLesTypesDuCode(String nom) {
        // Act
        Optional<TypeCritere> type = TypeCritere.parNom(nom);

        // Assert
        assertThat(type).contains(TypeCritere.valueOf(nom));
    }

    @ParameterizedTest
    @ValueSource(strings = {"DISPOSITIF", "organisme", "Runtime.exec"})
    void doitIgnorerUnTypeInconnu(String nom) {
        // Act
        Optional<TypeCritere> type = TypeCritere.parNom(nom);

        // Assert
        assertThat(type).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalides")
    void doitRefuserDesParametresHorsBornes(String cas, ThrowingCallable construction, String code) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(construction)
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("criteres", code));
    }

    static Stream<Arguments> invalides() {
        Set<ValeurRef> trop = Stream.generate(() -> new ValeurRef(UUID.randomUUID())).limit(Critere.VALEURS_MAXIMALES + 1L)
                .collect(Collectors.toSet());
        List<Critere> onze = Collections.nCopies(Criteres.MAXIMUM + 1, new Critere.DelaiAdmission(1));
        return Stream.of(
                Arguments.of("aucun organisme", (ThrowingCallable) () -> new Critere.Organisme(Set.of()), Critere.VALEURS_INVALIDES),
                Arguments.of("trop de spécimens", (ThrowingCallable) () -> new Critere.Specimen(trop), Critere.VALEURS_INVALIDES),
                Arguments.of("délai négatif", (ThrowingCallable) () -> new Critere.DelaiAdmission(-1), Critere.DELAI_INVALIDE),
                Arguments.of("délai supérieur à un an", (ThrowingCallable) () -> new Critere.DelaiAdmission(Critere.HEURES_MAXIMALES + 1),
                        Critere.DELAI_INVALIDE),
                Arguments.of("aucun critère", (ThrowingCallable) () -> new Criteres(List.of()), "surveillance.criteres.nombre-invalide"),
                Arguments.of("onze critères", (ThrowingCallable) () -> new Criteres(onze), "surveillance.criteres.nombre-invalide"));
    }

    @Test
    void doitAccepterLesBornesMaximales() {
        // Arrange
        Set<ValeurRef> cinquante = Stream.generate(() -> new ValeurRef(UUID.randomUUID())).limit(Critere.VALEURS_MAXIMALES)
                .collect(Collectors.toSet());

        // Act
        Criteres criteres = new Criteres(Collections.nCopies(Criteres.MAXIMUM, new Critere.Specimen(cinquante)));

        // Assert
        assertThat(criteres.liste()).hasSize(Criteres.MAXIMUM);
        assertThat(new Critere.DelaiAdmission(Critere.HEURES_MAXIMALES).heuresMinimum()).isEqualTo(Critere.HEURES_MAXIMALES);
        assertThat(new Critere.DelaiAdmission(0).type()).isEqualTo(TypeCritere.DELAI_ADMISSION);
        assertThat(new Critere.Specimen(cinquante).type()).isEqualTo(TypeCritere.SPECIMEN);
    }

    @ParameterizedTest(name = "{index}")
    @MethodSource("nullites")
    void doitRefuserUnFaitAbsent(ThrowingCallable construction) {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(construction);
    }

    static Stream<ThrowingCallable> nullites() {
        ResultatRef resultat = new ResultatRef(UUID.randomUUID());
        return Stream.of(
                () -> new FaitsResultat(null, SurveillanceFabrique.HEMOCULTURE, Set.of(), SurveillanceFabrique.ADMISSION, Optional.empty(), List.of()),
                () -> new FaitsResultat(resultat, null, Set.of(), SurveillanceFabrique.ADMISSION, Optional.empty(), List.of()),
                () -> new FaitsResultat(resultat, SurveillanceFabrique.HEMOCULTURE, Set.of(), null, Optional.empty(), List.of()),
                () -> new FaitsResultat(resultat, SurveillanceFabrique.HEMOCULTURE, Set.of(), SurveillanceFabrique.ADMISSION, null, List.of()),
                () -> new ValeurRef(null));
    }
}
