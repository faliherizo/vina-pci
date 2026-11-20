package ca.vinaitsolution.pci.surveillance.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.politique.PolitiqueAcquisition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceFabrique;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Acquisition nosocomiale ou communautaire d'un cas (ST-17, règle 4, ADR 0025). */
class AcquisitionDomaineTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final SejourRef SEJOUR = new SejourRef(UUID.fromString("00000000-0000-4000-8000-0000000005e1"));
    private static final LocalDateTime ADMISSION = LocalDateTime.parse("2026-11-01T08:00");

    @ParameterizedTest
    @CsvSource({"47, COMMUNAUTAIRE", "48, NOSOCOMIALE", "72, NOSOCOMIALE"})
    void doitComparerLeDebutAuSeuilApresLAdmission(long heures, AcquisitionCas attendue) {
        // Arrange
        PolitiqueAcquisition politique = new PolitiqueAcquisition(Optional.of(48));

        // Act
        AcquisitionCas acquisition = politique.acquisition(Optional.of(ADMISSION), ADMISSION.plusHours(heures));

        // Assert
        assertThat(acquisition).isEqualTo(attendue);
    }

    @Test
    void doitTenirPourCommunautaireUnCasSansSejour() {
        // Arrange
        PolitiqueAcquisition politique = new PolitiqueAcquisition(Optional.of(48));

        // Act
        AcquisitionCas acquisition = politique.acquisition(Optional.empty(), ADMISSION);

        // Assert
        assertThat(acquisition).isEqualTo(AcquisitionCas.COMMUNAUTAIRE);
    }

    @Test
    void doitResterIndetermineeSansSeuil() {
        // Arrange
        PolitiqueAcquisition politique = new PolitiqueAcquisition(Optional.empty());

        // Act
        AcquisitionCas acquisition = politique.acquisition(Optional.of(ADMISSION), ADMISSION.plusDays(5));

        // Assert
        assertThat(acquisition).isEqualTo(AcquisitionCas.INDETERMINEE);
    }

    @Test
    void doitExigerUnSeuilEventuel() {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new PolitiqueAcquisition(null));
    }

    @ParameterizedTest
    @CsvSource({"NOSOCOMIALE, true", "nosocomiale, false", "AUTRE, false"})
    void doitReconnaitreUneAcquisitionParSonNom(String nom, boolean attendu) {
        // Act
        Optional<AcquisitionCas> acquisition = AcquisitionCas.parNom(nom);

        // Assert
        assertThat(acquisition.isPresent()).isEqualTo(attendu);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 48, 720})
    void doitFixerUnSeuilDansLesBornes(int heures) {
        // Arrange
        ParametresSurveillance parametres = ParametresSurveillance.initiaux(LOCATAIRE);

        // Act
        parametres.fixerSeuilNosocomial(Optional.of(heures));

        // Assert
        assertThat(parametres.acquisition().seuilHeures()).contains(heures);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 721})
    void doitRefuserUnSeuilHorsBornes(int heures) {
        // Arrange
        ParametresSurveillance parametres = ParametresSurveillance.initiaux(LOCATAIRE);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> parametres.fixerSeuilNosocomial(Optional.of(heures)))
                .satisfies(erreur -> assertThat(erreur.erreurs())
                        .containsExactly(new ErreurChamp("seuilNosocomialHeures", "surveillance.parametres.seuil-invalide")));
    }

    @Test
    void doitPouvoirRetirerLeSeuil() {
        // Arrange
        ParametresSurveillance parametres = ParametresSurveillance.initiaux(LOCATAIRE);
        parametres.fixerSeuilNosocomial(Optional.of(48));

        // Act
        parametres.fixerSeuilNosocomial(Optional.empty());

        // Assert
        assertThat(parametres.acquisition().seuilHeures()).isEmpty();
    }

    @Test
    void doitExigerUnSeuilEventuelPourLesParametres() {
        // Arrange
        ParametresSurveillance parametres = ParametresSurveillance.initiaux(LOCATAIRE);

        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> parametres.fixerSeuilNosocomial(null));
    }

    @Test
    void doitSaisirUnConstatDAcquisitionIndeterminee() {
        // Act
        ConstatCas constat = SurveillanceFabrique.constat(LocalDate.parse("2026-11-03"));

        // Assert
        assertThat(constat.acquisition()).isEqualTo(AcquisitionCas.INDETERMINEE);
    }

    @Test
    void doitExigerUneAcquisition() {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> SurveillanceFabrique.constat(LocalDate.parse("2026-11-03")).rattache(null, Optional.empty()));
    }

    @Test
    void doitConserverLAcquisitionLorsDUneCorrection() {
        // Arrange
        Cas cas = Cas.declarer(new Cas.Identite(new CasId(UUID.randomUUID()), LOCATAIRE, new PatientRef(UUID.randomUUID())),
                SurveillanceFabrique.constat(LocalDate.parse("2026-11-03")).rattache(AcquisitionCas.NOSOCOMIALE, Optional.of(SEJOUR)),
                SurveillanceFabrique.AUTEURE, SurveillanceFabrique.SIGNALE_LE);
        ConstatCas correction = SurveillanceFabrique.constat(LocalDate.parse("2026-11-02"));

        // Act
        cas.corriger(correction, 0);

        // Assert
        assertThat(cas.constat().acquisition()).isEqualTo(AcquisitionCas.NOSOCOMIALE);
        assertThat(cas.constat().sejour()).contains(SEJOUR);
        assertThat(cas.constat().debut()).isEqualTo(LocalDate.parse("2026-11-02"));
    }

    @Test
    void doitExigerUnSejourOuSonAbsence() {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> SurveillanceFabrique.constat(LocalDate.parse("2026-11-03"))
                .rattache(AcquisitionCas.NOSOCOMIALE, null));
    }

    @Test
    void doitExigerLIdentifiantDuSejour() {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new SejourRef(null));
    }
}
