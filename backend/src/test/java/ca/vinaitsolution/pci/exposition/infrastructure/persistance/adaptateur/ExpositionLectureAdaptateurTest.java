package ca.vinaitsolution.pci.exposition.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.exposition.application.vue.CumulVue;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Periode;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.depot.ExpositionDepot;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * ST-70 d : les cumuls sont triés par la forme textuelle du type, quel que soit l'ordre rendu par le moteur (le regroupement n'en
 * garantit aucun).
 */
class ExpositionLectureAdaptateurTest {

    private static final UUID PREMIER = UUID.fromString("00000000-0000-4000-8000-0000000007a1");
    private static final UUID SECOND = UUID.fromString("00000000-0000-4000-8000-0000000007a2");

    @Test
    void doitTrierLesCumulsParTypeQuelQueSoitLOrdreDuMoteur() {
        // Arrange
        ExpositionDepot depot = mock(ExpositionDepot.class);
        when(depot.cumuls(any(), any(), any(), any())).thenReturn(List.of(new Object[] {SECOND, 0L, 1L}, new Object[] {PREMIER, 6L, 2L}));
        ExpositionLectureAdaptateur lecture = new ExpositionLectureAdaptateur(depot, null, mock(PorteeLocataire.class));

        // Act
        List<CumulVue> cumuls = lecture.cumuls(new LocataireId(UUID.randomUUID()), new InstallationRef(UUID.randomUUID()),
                new Periode(LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-31")));

        // Assert
        assertThat(cumuls).containsExactly(new CumulVue(PREMIER, 6, 2), new CumulVue(SECOND, 0, 1));
    }
}
