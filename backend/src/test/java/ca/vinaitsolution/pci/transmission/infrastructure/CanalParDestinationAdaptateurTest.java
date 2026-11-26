package ca.vinaitsolution.pci.transmission.infrastructure;

import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission.Issue;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PatientTransmis;
import ca.vinaitsolution.pci.transmission.doublure.CanalFixe;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique;
import ca.vinaitsolution.pci.transmission.infrastructure.canal.adaptateur.CanalParDestinationAdaptateur;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Aiguillage des envois par destination (ST-28) : chaque destination a son canal ; sans canal, non configurée. */
class CanalParDestinationAdaptateurTest {

    private static final PatientTransmis PATIENT = new PatientTransmis("D-1", LocalDate.of(1950, 1, 1), "F");

    private final CanalFixe siSpin = CanalFixe.rendant(Issue.ACCEPTEE);
    private final CanalFixe admission = new CanalFixe(false, new CanalTransmission.Resultat(Issue.NON_CONFIGUREE, Optional.empty()));
    private final CanalParDestinationAdaptateur canal = new CanalParDestinationAdaptateur(Map.of("SI_SPIN", siSpin, "ADMISSION", admission));

    @Test
    void doitEnvoyerParLeCanalDeLaDestination() {
        // Act
        CanalTransmission.Resultat resultat = canal.envoyer("SI_SPIN", TransmissionFabrique.charge(UUID.randomUUID(), UUID.randomUUID()),
                PATIENT);

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.ACCEPTEE);
        assertThat(siSpin.envois()).containsExactly(PATIENT);
        assertThat(admission.envois()).isEmpty();
    }

    @Test
    void doitSuivreLaConfigurationDuCanalDeLaDestination() {
        // Act
        boolean siSpinConfigure = canal.estConfiguree("SI_SPIN");

        // Assert
        assertThat(siSpinConfigure).isTrue();
        assertThat(canal.estConfiguree("ADMISSION")).isFalse();
        assertThat(canal.estConfiguree("INCONNUE")).isFalse();
    }

    @Test
    void doitRendreNonConfigureeUneDestinationSansCanal() {
        // Act
        CanalTransmission.Resultat resultat = canal.envoyer("INCONNUE", TransmissionFabrique.charge(UUID.randomUUID(), UUID.randomUUID()),
                PATIENT);

        // Assert
        assertThat(resultat).isEqualTo(new CanalTransmission.Resultat(Issue.NON_CONFIGUREE, Optional.empty()));
    }
}
