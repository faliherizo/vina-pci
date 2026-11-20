package ca.vinaitsolution.pci.analytique.domaine;

import ca.vinaitsolution.pci.analytique.domaine.entite.Indicateur;
import ca.vinaitsolution.pci.analytique.domaine.evenement.ExportNominatifProduit;
import ca.vinaitsolution.pci.analytique.domaine.service.CourbeCas;
import ca.vinaitsolution.pci.analytique.domaine.service.Pseudonymes;
import ca.vinaitsolution.pci.analytique.domaine.valeur.CodeIndicateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Denominateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.FormatFichier;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Formule;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Granularite;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Periode;
import ca.vinaitsolution.pci.analytique.domaine.valeur.PermissionAnalytique;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Signature;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Taux;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.analytique.doublure.AnalytiqueFabrique;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Domaine analytique (ST-08) : formule, taux (CA-1), version (CA-5), courbe (CA-4), pseudonymes (CA-2), période (règle 6). */
class AnalytiqueDomaineTest {

    private static final LocalDate PREMIER_MARS = LocalDate.parse("2026-03-01");

    @ParameterizedTest(name = "{0} cas / {1} × {2} → {3}")
    @CsvSource({"3, 220, 1000, 13.64", "1, 3, 100, 33.33", "2, 3, 1, 0.67", "0, 10, 1000, 0.00"})
    void doitCalculerLeTauxArrondiADeuxDecimales(long numerateur, long denominateur, int multiplicateur, String attendu) {
        // Act
        Optional<BigDecimal> valeur = new Taux(numerateur, denominateur, multiplicateur).valeur();

        // Assert
        assertThat(valeur).contains(new BigDecimal(attendu));
    }

    @Test
    void doitRendreUnTauxNonCalculableSansDenominateur() {
        // Act
        Optional<BigDecimal> valeur = new Taux(4, 0, 1000).valeur();

        // Assert
        assertThat(valeur).isEmpty();
    }

    @Test
    void doitIncrementerLaVersionAChaqueRevision() {
        // Arrange
        Indicateur indicateur = AnalytiqueFabrique.indicateur(new LocataireId(UUID.randomUUID()), "sarm-1000");
        Formule nouvelle = new Formule(AnalytiqueFabrique.PROGRAMME, Set.of(), new Denominateur.Exposition(AnalytiqueFabrique.VENTILATEUR), 1);
        Signature revision = new Signature(AnalytiqueFabrique.AUTEURE, AnalytiqueFabrique.LE.plusSeconds(60));

        // Act
        indicateur.reviser(nouvelle, revision);

        // Assert
        assertThat(indicateur.suivi()).isEqualTo(new Indicateur.Suivi(2, revision));
        assertThat(indicateur.formule()).isEqualTo(nouvelle);
        assertThat(indicateur.formule().denominateur().nom()).isEqualTo("EXPOSITION");
        assertThat(indicateur.identite().code()).isEqualTo(new CodeIndicateur("sarm-1000"));
        assertThat(indicateur.libelles()).containsEntry("fr-CA", "SARM nosocomial");
        assertThat(indicateur.locataire()).isEqualTo(indicateur.identite().locataire());
        assertThat(indicateur.id()).isEqualTo(indicateur.identite().id());
    }

    @Test
    void doitCreerUnIndicateurEnVersionUnSurLesPatientsJours() {
        // Act
        Indicateur indicateur = AnalytiqueFabrique.indicateur(new LocataireId(UUID.randomUUID()), "sarm-1000");

        // Assert
        assertThat(indicateur.suivi().version()).isEqualTo(1);
        assertThat(indicateur.formule().denominateur().nom()).isEqualTo("PATIENTS_JOURS");
        assertThat(indicateur.formule().multiplicateur()).isEqualTo(1000);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, Formule.MULTIPLICATEUR_MAXIMAL + 1})
    void doitRefuserUnMultiplicateurHorsBornes(int multiplicateur) {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new Formule(AnalytiqueFabrique.PROGRAMME, Set.of(),
                new Denominateur.PatientsJours(), multiplicateur));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, Formule.MULTIPLICATEUR_MAXIMAL})
    void doitAccepterLesMultiplicateursLimites(int multiplicateur) {
        // Act
        boolean valide = Formule.estMultiplicateurValide(multiplicateur);

        // Assert
        assertThat(valide).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "SARM", "sarm_1000", "a2345678901234567890123456789012345678901"})
    void doitRefuserUnCodeMalForme(String code) {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new CodeIndicateur(code));
    }

    @Test
    void doitConstruireUneCourbeQuotidienneJoursSansCasCompris() {
        // Arrange
        Periode periode = new Periode(PREMIER_MARS, PREMIER_MARS.plusDays(3));

        // Act
        List<CourbeCas.Point> points = CourbeCas.construire(Map.of(PREMIER_MARS.plusDays(1), 2L, PREMIER_MARS.plusDays(3), 1L), periode,
                Granularite.JOUR);

        // Assert
        assertThat(points).containsExactly(new CourbeCas.Point(PREMIER_MARS, 0), new CourbeCas.Point(PREMIER_MARS.plusDays(1), 2),
                new CourbeCas.Point(PREMIER_MARS.plusDays(2), 0), new CourbeCas.Point(PREMIER_MARS.plusDays(3), 1));
    }

    @Test
    void doitRegrouperParSemaineDepuisLePremierJourEtTronquerLaDerniere() {
        // Arrange
        Periode periode = new Periode(PREMIER_MARS, PREMIER_MARS.plusDays(9));

        // Act
        List<CourbeCas.Point> points = CourbeCas.construire(Map.of(PREMIER_MARS, 1L, PREMIER_MARS.plusDays(6), 2L,
                PREMIER_MARS.plusDays(7), 4L, PREMIER_MARS.plusDays(12), 8L), periode, Granularite.SEMAINE);

        // Assert
        assertThat(points).containsExactly(new CourbeCas.Point(PREMIER_MARS, 3), new CourbeCas.Point(PREMIER_MARS.plusDays(7), 4));
    }

    @Test
    void doitDonnerUnPseudonymeStableDansUnExportEtDistinctDUnExportALAutre() {
        // Arrange
        UUID patient = UUID.randomUUID();
        UUID export = UUID.randomUUID();

        // Act
        String pseudonyme = Pseudonymes.de(export, patient);

        // Assert
        assertThat(pseudonyme).matches("P-[0-9A-F]{8}").isEqualTo(Pseudonymes.de(export, patient))
                .isNotEqualTo(Pseudonymes.de(UUID.randomUUID(), patient)).doesNotContain(patient.toString().substring(0, 8));
    }

    @Test
    void doitSaisirUnePeriodeDUnAnBissextile() {
        // Act
        Periode periode = Periode.saisie(Optional.of(LocalDate.parse("2028-01-01")), Optional.of(LocalDate.parse("2028-12-31")));

        // Assert
        assertThat(periode.fin()).isEqualTo(LocalDate.parse("2028-12-31"));
    }

    @Test
    void doitExigerLesDeuxBornesDeLaPeriode() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> Periode.saisie(Optional.empty(), Optional.empty()))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("debut", "analytique.periode.debut-requis"), new ErreurChamp("fin", "analytique.periode.fin-requise"));
    }

    @Test
    void doitExigerLeDebutSeulementQuandLaFinEstSaisie() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> Periode.saisie(Optional.empty(), Optional.of(PREMIER_MARS)))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("debut", "analytique.periode.debut-requis"));
    }

    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource({"2026-03-02, 2026-03-01", "2026-01-01, 2027-01-02"})
    void doitRefuserUnePeriodeInverseeOuTropLongue(LocalDate debut, LocalDate fin) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> Periode.saisie(Optional.of(debut), Optional.of(fin)))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("fin", "analytique.periode.invalide"));
    }

    @Test
    void doitRefuserUnePeriodeInvalideConstruiteDirectement() {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new Periode(PREMIER_MARS, PREMIER_MARS.minusDays(1)));
    }

    @ParameterizedTest
    @CsvSource({"csv, CSV", "XLSX, XLSX", "Docx, DOCX", "pptx, PPTX"})
    void doitReconnaitreLesFormatsSansEgardALaCasse(String nom, FormatFichier attendu) {
        // Act
        Optional<FormatFichier> format = FormatFichier.parNom(nom);

        // Assert
        assertThat(format).contains(attendu);
    }

    @Test
    void doitIgnorerUnFormatOuUneGranulariteInconnus() {
        // Act
        Optional<FormatFichier> format = FormatFichier.parNom("odt");

        // Assert
        assertThat(format).isEmpty();
        assertThat(Granularite.parNom("MOIS")).isEmpty();
        assertThat(Granularite.parNom("SEMAINE")).contains(Granularite.SEMAINE);
        assertThat(PermissionAnalytique.EXPORTER_NOMINATIF.code()).isEqualTo("analytique.exporter-nominatif");
    }

    @Test
    void doitFigerLesPatientsDeLEvenementDExport() {
        // Arrange
        UUID patient = UUID.randomUUID();
        List<UUID> patients = new ArrayList<>(List.of(patient));

        // Act
        ExportNominatifProduit evenement = new ExportNominatifProduit(new LocataireId(UUID.randomUUID()), "conseillere", UUID.randomUUID(),
                patients, "Enquête");

        // Assert
        assertThat(evenement.patients()).containsExactly(patient).isNotSameAs(patients).isUnmodifiable();
    }

    @ParameterizedTest(name = "{index}")
    @MethodSource("nullites")
    void doitRefuserUneDonneeAbsente(ThrowingCallable construction) {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(construction);
    }

    static Stream<ThrowingCallable> nullites() {
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        IndicateurId id = new IndicateurId(UUID.randomUUID());
        CodeIndicateur code = new CodeIndicateur("taux");
        Signature signature = new Signature(AnalytiqueFabrique.AUTEURE, AnalytiqueFabrique.LE);
        Indicateur.Identite identite = new Indicateur.Identite(id, locataire, code);
        Formule formule = AnalytiqueFabrique.formule();
        UUID export = UUID.randomUUID();
        return Stream.of(
                () -> new IndicateurId(null), () -> new ValeurRef(null), () -> new CodeIndicateur(null),
                () -> new Signature(null, AnalytiqueFabrique.LE), () -> new Signature(AnalytiqueFabrique.AUTEURE, null),
                () -> new Indicateur.Identite(null, locataire, code), () -> new Indicateur.Identite(id, null, code),
                () -> new Indicateur.Identite(id, locataire, null), () -> new Indicateur.Suivi(1, null),
                () -> new Indicateur(null, Map.of(), formule, new Indicateur.Suivi(1, signature)),
                () -> new Indicateur(identite, null, formule, new Indicateur.Suivi(1, signature)),
                () -> new Indicateur(identite, Map.of(), null, new Indicateur.Suivi(1, signature)),
                () -> new Indicateur(identite, Map.of(), formule, null),
                () -> Indicateur.creer(identite, Map.of(), formule, signature).reviser(null, signature),
                () -> new Formule(null, Set.of(), new Denominateur.PatientsJours(), 1),
                () -> new Formule(AnalytiqueFabrique.PROGRAMME, null, new Denominateur.PatientsJours(), 1),
                () -> new Formule(AnalytiqueFabrique.PROGRAMME, Set.of(), null, 1), () -> new Denominateur.Exposition(null),
                () -> new Periode(null, PREMIER_MARS), () -> new Periode(PREMIER_MARS, null),
                () -> new ExportNominatifProduit(null, "a", export, List.of(), "m"),
                () -> new ExportNominatifProduit(locataire, null, export, List.of(), "m"),
                () -> new ExportNominatifProduit(locataire, "a", null, List.of(), "m"),
                () -> new ExportNominatifProduit(locataire, "a", export, null, "m"),
                () -> new ExportNominatifProduit(locataire, "a", export, List.of(), null));
    }
}
