package ca.vinaitsolution.pci.analytique.domaine;

import ca.vinaitsolution.pci.analytique.domaine.entite.ExerciceFinancier;
import ca.vinaitsolution.pci.analytique.domaine.exception.ExerciceIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.exception.NomExerciceDejaUtilise;
import ca.vinaitsolution.pci.analytique.domaine.exception.VentilationImpossible;
import ca.vinaitsolution.pci.analytique.domaine.service.VentilationTaux;
import ca.vinaitsolution.pci.analytique.domaine.valeur.AxeVentilation;
import ca.vinaitsolution.pci.analytique.domaine.valeur.BornesPeriode;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ExerciceId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.LigneVentilee;
import ca.vinaitsolution.pci.analytique.domaine.valeur.NomExercice;
import ca.vinaitsolution.pci.analytique.domaine.valeur.PeriodeFinanciere;
import ca.vinaitsolution.pci.analytique.domaine.valeur.StrategieGenerationPeriodes;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Taux;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ExceptionMetier;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Calendrier financier et ventilation (ST-16 b, règles 9 à 11) : invariants de l'exercice, stratégies, regroupement des taux. */
class CalendrierDomaineTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final LocalDate AVRIL = LocalDate.parse("2026-04-01");

    private static BornesPeriode bornes(String debut, String fin) {
        return new BornesPeriode(LocalDate.parse(debut), LocalDate.parse(fin));
    }

    private static ExerciceFinancier exercice(List<BornesPeriode> periodes) {
        return new ExerciceFinancier(new ExerciceId(UUID.randomUUID()), LOCATAIRE, new NomExercice("2026-2027"), periodes);
    }

    static Stream<Arguments> calendriersInvalides() {
        return Stream.of(
                Arguments.of("aucune période", List.of(), new ErreurChamp("periodes", ExerciceFinancier.PERIODES_REQUISES)),
                Arguments.of("trop de périodes", Collections.nCopies(54, bornes("2026-04-01", "2026-04-01")),
                        new ErreurChamp("periodes", ExerciceFinancier.PERIODES_REQUISES)),
                Arguments.of("période inversée", List.of(bornes("2026-04-01", "2026-09-30"), bornes("2026-10-01", "2026-09-01")),
                        new ErreurChamp("periodes[1].fin", ExerciceFinancier.PERIODE_INVERSEE)),
                Arguments.of("chevauchement", List.of(bornes("2026-04-01", "2026-09-30"), bornes("2026-09-30", "2027-03-31")),
                        new ErreurChamp("periodes[1].debut", ExerciceFinancier.PERIODES_NON_CONTIGUES)),
                Arguments.of("trou", List.of(bornes("2026-04-01", "2026-09-30"), bornes("2026-10-03", "2027-03-31")),
                        new ErreurChamp("periodes[1].debut", ExerciceFinancier.PERIODES_NON_CONTIGUES)),
                Arguments.of("plus de 366 jours", List.of(bornes("2026-04-01", "2027-04-02")),
                        new ErreurChamp("periodes", ExerciceFinancier.TROP_LONG)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calendriersInvalides")
    void doitRefuserUnCalendrierInvalideSurLaPremierePeriodeFautive(String cas, List<BornesPeriode> periodes, ErreurChamp attendue) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> exercice(periodes))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(attendue));
    }

    static Stream<Arguments> calendriersAuxBornes() {
        return Stream.of(
                Arguments.of("53 périodes d'un jour", Stream.iterate(AVRIL, jour -> jour.plusDays(1)).limit(ExerciceFinancier.PERIODES_MAXIMALES)
                        .map(jour -> new BornesPeriode(jour, jour)).toList()),
                Arguments.of("366 jours exactement", List.of(bornes("2026-04-01", "2027-04-01"))));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calendriersAuxBornes")
    void doitAccepterUnCalendrierAuxBornesExactes(String cas, List<BornesPeriode> periodes) {
        // Act
        ExerciceFinancier exercice = exercice(periodes);

        // Assert
        assertThat(exercice.periodes()).hasSameSizeAs(periodes);
    }

    @Test
    void doitNumeroterLesPeriodesEtBornerLExercice() {
        // Act
        ExerciceFinancier exercice = exercice(StrategieGenerationPeriodes.TREIZE_PERIODES.generer(AVRIL));

        // Assert
        assertThat(exercice.periodes()).extracting(PeriodeFinanciere::numero).containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13);
        assertThat(exercice.periode(2)).get().extracting(PeriodeFinanciere::bornes).isEqualTo(bornes("2026-04-29", "2026-05-26"));
        assertThat(exercice.periode(14)).isEmpty();
        assertThat(exercice.bornes()).isEqualTo(bornes("2026-04-01", "2027-03-31"));
    }

    @Test
    void doitRedefinirLesPeriodesSousLesMemesInvariants() {
        // Arrange
        ExerciceFinancier exercice = exercice(List.of(bornes("2026-04-01", "2027-03-31")));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> exercice.redefinir(List.of(bornes("2026-04-01", "2026-05-01"), bornes("2026-05-03", "2027-03-31"))));
    }

    @Test
    void doitProposerDesMoisCivilsGlissants() {
        // Act
        List<BornesPeriode> periodes = StrategieGenerationPeriodes.MENSUELLE.generer(LocalDate.parse("2026-01-31"));

        // Assert
        assertThat(periodes.getFirst()).isEqualTo(bornes("2026-01-31", "2026-02-27"));
        assertThat(periodes).hasSize(12);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " 2026", "2026 ", "abcdefghijklmnopqrstuvwxyzabcdefghijklmno"})
    void doitRefuserUnNomInvalide(String nom) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new NomExercice(nom))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(new ErreurChamp("nom", NomExercice.INVALIDE)));
    }

    @Test
    void doitExigerLesBornes() {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new BornesPeriode(AVRIL, null));
    }

    @Test
    void doitCompterLesJoursBornesIncluses() {
        // Act
        long jours = bornes("2026-04-01", "2026-04-28").jours();

        // Assert
        assertThat(jours).isEqualTo(28);
    }

    @Test
    void doitRetrouverUneStrategieEtUnAxeParLeurNom() {
        // Act
        Optional<StrategieGenerationPeriodes> strategie = StrategieGenerationPeriodes.parNom("MENSUELLE");

        // Assert
        assertThat(strategie).contains(StrategieGenerationPeriodes.MENSUELLE);
        assertThat(StrategieGenerationPeriodes.parNom("ANNUELLE")).isEmpty();
        assertThat(AxeVentilation.parNom("MEDECIN")).contains(AxeVentilation.MEDECIN);
        assertThat(AxeVentilation.parNom("AXE_INCONNU")).isEmpty();
    }

    @Test
    void doitVentilerSurLUnionDesValeursTrieesParCle() {
        // Act
        List<LigneVentilee> lignes = VentilationTaux.ventiler(Map.of("b", 2L, "c", 1L), Map.of("a", 100L, "b", 400L), 1000);

        // Assert
        assertThat(lignes).containsExactly(new LigneVentilee("a", new Taux(0, 100, 1000)), new LigneVentilee("b", new Taux(2, 400, 1000)),
                new LigneVentilee("c", new Taux(1, 0, 1000)));
    }

    @Test
    void doitExigerLaCleDUneLigne() {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new LigneVentilee(null, new Taux(0, 0, 1)));
    }

    static Stream<Arguments> exceptions() {
        return Stream.of(Arguments.of(new ExerciceIntrouvable(), "analytique.exercice.introuvable"),
                Arguments.of(new NomExerciceDejaUtilise(), "analytique.exercice.nom-deja-utilise"),
                Arguments.of(new VentilationImpossible(VentilationImpossible.TROP_DE_SEJOURS), "analytique.ventilation.trop-de-sejours"));
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("exceptions")
    void doitPorterUnCodeStable(ExceptionMetier exception, String code) {
        // Act
        String porte = exception.code();

        // Assert
        assertThat(porte).isEqualTo(code);
    }
}
