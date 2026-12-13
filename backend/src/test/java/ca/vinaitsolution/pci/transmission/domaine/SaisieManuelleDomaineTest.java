package ca.vinaitsolution.pci.transmission.domaine;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.domaine.entite.Designation;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.exception.SaisieManuelleImpossible;
import ca.vinaitsolution.pci.transmission.domaine.valeur.DestinationTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PermissionTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.StatutTransmission;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.MAINTENANT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Déclarations SI-SPIN saisies à la main (ST-76, réponses E-115 et E-117) : mode de la désignation et règles de la transmission. */
class SaisieManuelleDomaineTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final Acteur CONSEILLERE = new Acteur("conseillere-demo");
    private static final Instant PLUS_TARD = MAINTENANT.plusSeconds(3600);

    @ParameterizedTest
    @CsvSource({"true, SI_SPIN, true", "true, ADMISSION, false", "false, SI_SPIN, false", "false, ADMISSION, false"})
    void doitNeFaireSaisirALaMainQueLesDeclarationsSiSpinEnModeManuel(boolean manuel, DestinationTransmission destination, boolean attendu) {
        // Arrange
        Designation designation = new Designation(LOCATAIRE, Optional.empty(), Set.of(), false, manuel);

        // Act
        boolean aSaisir = designation.aSaisirALaMain(destination);

        // Assert
        assertThat(aSaisir).isEqualTo(attendu);
    }

    @Test
    void doitRestaurerLeModeAutomatiqueParDefaut() {
        // Act
        Designation aucune = Designation.aucune(LOCATAIRE);

        // Assert
        assertThat(aucune.declarationsManuelles()).isFalse();
    }

    @Test
    void doitMettreUneDeclarationASaisirSansCompterDeTentative() {
        // Arrange
        Transmission transmission = TransmissionFabrique.preparee(LOCATAIRE, MAINTENANT);
        transmission.nonConfiguree(MAINTENANT);

        // Act
        transmission.aSaisir(PLUS_TARD);

        // Assert
        assertThat(transmission.suivi()).isEqualTo(new Transmission.Suivi(StatutTransmission.A_SAISIR, 0, PLUS_TARD, Optional.empty(),
                Optional.empty(), Optional.empty()));
    }

    @Test
    void doitReprendreUneDeclarationASaisirPourEnvoiImmediat() {
        // Arrange
        Transmission transmission = TransmissionFabrique.preparee(LOCATAIRE, MAINTENANT);
        transmission.aSaisir(MAINTENANT);

        // Act
        transmission.reprendre(PLUS_TARD);

        // Assert
        assertThat(transmission.suivi()).isEqualTo(new Transmission.Suivi(StatutTransmission.EN_ATTENTE, 0, PLUS_TARD, Optional.empty(),
                Optional.empty(), Optional.empty()));
    }

    @Test
    void doitRefuserDeReprendreUneDeclarationQuiNEstPasASaisir() {
        // Arrange
        Transmission transmission = TransmissionFabrique.preparee(LOCATAIRE, MAINTENANT);

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> transmission.reprendre(PLUS_TARD));
    }

    @Test
    void doitConserverLAuteurEtLeMomentDeLaSaisieManuelle() {
        // Arrange
        Transmission transmission = TransmissionFabrique.preparee(LOCATAIRE, MAINTENANT);
        transmission.aSaisir(MAINTENANT);

        // Act
        transmission.saisieManuellement(CONSEILLERE, PLUS_TARD);

        // Assert
        assertThat(transmission.suivi()).isEqualTo(new Transmission.Suivi(StatutTransmission.SAISIE_MANUELLE, 0, PLUS_TARD, Optional.empty(),
                Optional.of(PLUS_TARD), Optional.of(CONSEILLERE)));
    }

    @Test
    void doitPermettreDeSaisirALaMainUneDeclarationRefuseeParSiSpin() {
        // Arrange
        Transmission transmission = TransmissionFabrique.preparee(LOCATAIRE, MAINTENANT);
        transmission.refusee("format-invalide", MAINTENANT);

        // Act
        transmission.saisieManuellement(CONSEILLERE, PLUS_TARD);

        // Assert
        assertThat(transmission.suivi().statut()).isEqualTo(StatutTransmission.SAISIE_MANUELLE);
        assertThat(transmission.suivi().motif()).isEmpty();
    }

    @ParameterizedTest
    @EnumSource(value = StatutTransmission.class, names = {"EN_ATTENTE", "TRANSMISE", "SAISIE_MANUELLE"})
    void doitRefuserDeSaisirUneDeclarationNiASaisirNiEnException(StatutTransmission statut) {
        // Arrange
        Transmission preparee = TransmissionFabrique.preparee(LOCATAIRE, MAINTENANT);
        Transmission transmission = new Transmission(preparee.identite(), new Transmission.Suivi(statut, 1, MAINTENANT, Optional.empty(),
                Optional.empty(), Optional.empty()));

        // Act & Assert
        assertThatExceptionOfType(SaisieManuelleImpossible.class).isThrownBy(() -> transmission.saisieManuellement(CONSEILLERE, PLUS_TARD))
                .extracting(SaisieManuelleImpossible::code).isEqualTo("transmission.saisie-impossible");
    }

    @Test
    void doitRefuserDeSaisirALaMainUnRenvoiAuSystemeDAdmission() {
        // Arrange
        Transmission portage = TransmissionFabrique.portagePrepare(LOCATAIRE, MAINTENANT);
        portage.refusee("format-invalide", MAINTENANT);

        // Act & Assert
        assertThatExceptionOfType(SaisieManuelleImpossible.class).isThrownBy(() -> portage.saisieManuellement(CONSEILLERE, PLUS_TARD));
    }

    @Test
    void doitExigerLAuteurDeLaSaisie() {
        // Arrange
        Transmission transmission = TransmissionFabrique.preparee(LOCATAIRE, MAINTENANT);
        transmission.aSaisir(MAINTENANT);

        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> transmission.saisieManuellement(null, PLUS_TARD));
    }

    @Test
    void doitExigerUnSuiviDeSaisieRenseigne() {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new Transmission.Suivi(StatutTransmission.EN_ATTENTE, 0, MAINTENANT, Optional.empty(),
                Optional.empty(), null));
    }

    @Test
    void doitNommerLaPermissionDeSaisie() {
        // Act
        String code = PermissionTransmission.SAISIR.code();

        // Assert
        assertThat(code).isEqualTo("transmission.saisir");
    }
}
