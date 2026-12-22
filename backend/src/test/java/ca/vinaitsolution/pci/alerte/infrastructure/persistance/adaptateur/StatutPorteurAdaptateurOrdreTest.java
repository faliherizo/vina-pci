package ca.vinaitsolution.pci.alerte.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.alerte.application.vue.PortageActifVue;
import ca.vinaitsolution.pci.alerte.doublure.AlerteFabrique;
import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PortageId;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** ST-22 : des portages commencés le même jour sont départagés par leur identifiant, quel que soit l'ordre rendu par le dépôt. */
class StatutPorteurAdaptateurOrdreTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final PatientRef PATIENT = new PatientRef(UUID.randomUUID());
    private static final UUID PREMIER = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final UUID SECOND = UUID.fromString("00000000-0000-4000-8000-000000000002");

    private static Portage portage(UUID id) {
        return Portage.declarer(new PortageId(id), LOCATAIRE, new Portage.Declaration(PATIENT, AlerteFabrique.EPC, AlerteFabrique.DEBUT,
                Optional.empty(), AlerteFabrique.CONSEILLERE));
    }

    @Test
    void doitDepartagerParLeurIdentifiantLesPortagesDuMemeJour() {
        // Arrange
        PortageRepository portages = mock(PortageRepository.class);
        when(portages.actifsLe(any(), any(), any())).thenReturn(List.of(portage(SECOND), portage(PREMIER)));

        // Act
        List<PortageActifVue> actifs = new StatutPorteurAdaptateur(portages).actifsLe(LOCATAIRE, PATIENT.valeur().toString(),
                AlerteFabrique.DEBUT);

        // Assert
        assertThat(actifs).extracting(PortageActifVue::portageId).containsExactly(PREMIER, SECOND);
    }
}
