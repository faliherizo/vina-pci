package ca.vinaitsolution.pci.exposition.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.vue.PeriodeDenominateurVue;
import ca.vinaitsolution.pci.parcours.application.port.PresenceSejours;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** ST-08 : les patients-jours publiés sont ceux du parcours, pour l'installation et la période demandées. */
class RepertoireDenominateursAdaptateurTest {

    @Test
    void doitPublierLesPatientsJoursDuParcoursPourLaPeriodeDemandee() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        String installation = UUID.randomUUID().toString();
        LocalDate debut = LocalDate.parse("2026-03-01");
        LocalDate fin = LocalDate.parse("2026-03-31");
        PresenceSejours presence = mock(PresenceSejours.class);
        when(presence.patientsJours(locataire, installation, debut, fin)).thenReturn(22L);
        RepertoireDenominateursAdaptateur repertoire = new RepertoireDenominateursAdaptateur(null, null, presence);

        // Act
        long patientsJours = repertoire.patientsJours(locataire, new PeriodeDenominateurVue(installation, debut, fin));

        // Assert
        assertThat(patientsJours).isEqualTo(22L);
    }
}
