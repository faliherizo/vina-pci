package ca.vinaitsolution.pci.transmission.domaine;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.domaine.entite.Designation;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.evenement.DonneesPatientTransmises;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargeTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PatientTransmis;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PermissionTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.StatutTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.TransmissionId;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.ETAT;
import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.MAINTENANT;
import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.PROGRAMME;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Règles des transmissions (ST-07 a) : déclencheur désigné, reprises espacées et bornées (CA-2), non configurée sans perte (CA-2 bis). */
class TransmissionDomaineTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());

    @ParameterizedTest
    @CsvSource({"true, true, true", "false, true, false", "true, false, false"})
    void doitDeclencherSeulementSurLEtatEtUnProgrammeDesignes(boolean bonEtat, boolean bonProgramme, boolean attendu) {
        // Arrange
        Designation designation = new Designation(LOCATAIRE, Optional.of(ETAT), Set.of(PROGRAMME), false, false);
        UUID etat = bonEtat ? ETAT : UUID.randomUUID();
        UUID programme = bonProgramme ? PROGRAMME : UUID.randomUUID();

        // Act
        boolean declenche = designation.declenche(etat, programme);

        // Assert
        assertThat(declenche).isEqualTo(attendu);
    }

    @Test
    void doitNeRienDeclencherSansDesignation() {
        // Act
        boolean declenche = Designation.aucune(LOCATAIRE).declenche(ETAT, PROGRAMME);

        // Assert
        assertThat(declenche).isFalse();
    }

    @Test
    void doitPreparerUneTransmissionEnAttenteDistribuableAussitot() {
        // Act
        Transmission transmission = TransmissionFabrique.preparee(LOCATAIRE, MAINTENANT);

        // Assert
        assertThat(transmission.suivi()).isEqualTo(new Transmission.Suivi(StatutTransmission.EN_ATTENTE, 0, MAINTENANT, Optional.empty(),
                Optional.empty(), Optional.empty()));
    }

    @Test
    void doitEspacerLesReprisesDUneDestinationIndisponible() {
        // Arrange
        Transmission transmission = TransmissionFabrique.preparee(LOCATAIRE, MAINTENANT);
        transmission.indisponible(MAINTENANT);

        // Act
        transmission.indisponible(MAINTENANT);

        // Assert
        assertThat(transmission.suivi().tentatives()).isEqualTo(2);
        assertThat(transmission.suivi().prochainEssai()).isEqualTo(MAINTENANT.plus(Duration.ofMinutes(4)));
        assertThat(transmission.suivi().statut()).isEqualTo(StatutTransmission.EN_ATTENTE);
    }

    @Test
    void doitBornerLAttenteAVingtQuatreHeures() {
        // Arrange
        Transmission preparee = TransmissionFabrique.preparee(LOCATAIRE, MAINTENANT);
        Transmission transmission = new Transmission(preparee.identite(), new Transmission.Suivi(StatutTransmission.EN_ATTENTE, 11, MAINTENANT,
                Optional.empty(), Optional.empty(), Optional.empty()));

        // Act
        transmission.indisponible(MAINTENANT);

        // Assert
        assertThat(transmission.suivi().prochainEssai()).isEqualTo(MAINTENANT.plus(Transmission.ATTENTE_MAXIMALE));
    }

    @Test
    void doitGarderEnAttenteSansTentativeUneDestinationNonConfiguree() {
        // Arrange
        Transmission transmission = TransmissionFabrique.preparee(LOCATAIRE, MAINTENANT);

        // Act
        transmission.nonConfiguree(MAINTENANT);

        // Assert
        assertThat(transmission.suivi()).isEqualTo(new Transmission.Suivi(StatutTransmission.EN_ATTENTE, 0,
                MAINTENANT.plus(Transmission.REVUE_NON_CONFIGUREE), Optional.of("destination-non-configuree"), Optional.empty(),
                Optional.empty()));
    }

    @Test
    void doitMarquerUneTransmissionAccepteeOuRefusee() {
        // Arrange
        Transmission acceptee = TransmissionFabrique.preparee(LOCATAIRE, MAINTENANT);
        Transmission refusee = TransmissionFabrique.preparee(LOCATAIRE, MAINTENANT);
        refusee.refusee("format-invalide", MAINTENANT);

        // Act
        acceptee.transmise(MAINTENANT);

        // Assert
        assertThat(acceptee.suivi().statut()).isEqualTo(StatutTransmission.TRANSMISE);
        assertThat(acceptee.suivi().transmiseLe()).contains(MAINTENANT);
        assertThat(refusee.suivi().statut()).isEqualTo(StatutTransmission.EXCEPTION);
        assertThat(refusee.suivi().motif()).contains("format-invalide");
        assertThat(PermissionTransmission.ADMINISTRER.code()).isEqualTo("transmission.administrer");
    }

    @Test
    void doitRefuserUnIdentifiantAbsent() {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new TransmissionId(null));
    }

    @Test
    void doitRefuserUneDesignationSansTenant() {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> Designation.aucune(null));
    }

    /** ST-07 c : une charge préparée avant l'ajout du patient se relit sans patient. */
    @Test
    void doitLireUneChargeSansPatientCommeAbsente() {
        // Act
        ChargeTransmission charge = new ChargeTransmission(UUID.randomUUID(), null, PROGRAMME, Optional.empty(), LocalDate.of(2026, 11, 1), ETAT,
                MAINTENANT);

        // Assert
        assertThat(charge.patient()).isEmpty();
    }

    @Test
    void doitMasquerLesDonneesDuPatientTransmis() {
        // Act
        PatientTransmis patient = new PatientTransmis("D-1001", LocalDate.of(1949, 9, 23), "F");

        // Assert
        assertThat(patient.toString()).doesNotContain("D-1001").doesNotContain("1949").contains("***");
    }

    @Test
    void doitExigerLeDossierDuPatientTransmis() {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new PatientTransmis(null, LocalDate.of(1949, 9, 23), "F"));
    }

    @Test
    void doitExigerLaDestinationDeLaDivulgation() {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new DonneesPatientTransmises(new LocataireId(UUID.randomUUID()), UUID.randomUUID(),
                UUID.randomUUID(), null));
    }
}
