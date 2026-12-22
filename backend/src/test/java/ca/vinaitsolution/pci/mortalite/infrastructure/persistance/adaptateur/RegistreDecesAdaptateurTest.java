package ca.vinaitsolution.pci.mortalite.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesVue;
import ca.vinaitsolution.pci.mortalite.application.vue.PeriodeDecesVue;
import ca.vinaitsolution.pci.mortalite.doublure.MortaliteFabrique;
import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.DecesId;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Imputabilite;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.depot.DecesDepot;
import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.jpa.DecesJpa;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** L'ordre de PostgreSQL (date décroissante, puis identifiant textuel) est rétabli quel que soit l'ordre rendu par le moteur. */
class RegistreDecesAdaptateurTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final LocalDate OCTOBRE = LocalDate.parse("2026-10-01");
    private static final UUID PREMIER = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final UUID SECOND = UUID.fromString("00000000-0000-4000-8000-000000000002");

    private static DecesJpa deces(UUID id, LocalDate date) {
        return new DecesJpa(Deces.declarer(new Deces.Identite(new DecesId(id), LOCATAIRE, new PatientRef(UUID.randomUUID())),
                new Deces.Constat(new InstallationRef(UUID.randomUUID()), date, Optional.of(MortaliteFabrique.CAUSE), Imputabilite.ATTRIBUABLE),
                MortaliteFabrique.CONSEILLERE));
    }

    @Test
    void doitDepartagerParLeurIdentifiantLesDecesDuMemeJour() {
        // Arrange
        DecesDepot depot = mock(DecesDepot.class);
        when(depot.periode(any(), any(), any())).thenReturn(List.of(deces(SECOND, OCTOBRE), deces(PREMIER, OCTOBRE)));
        RegistreDecesAdaptateur registre = new RegistreDecesAdaptateur(depot, mock(PorteeLocataire.class));

        // Act
        List<DecesVue> lus = registre.periode(LOCATAIRE, new PeriodeDecesVue(OCTOBRE, OCTOBRE, Optional.empty()), 10);

        // Assert
        assertThat(lus).extracting(DecesVue::id).containsExactly(PREMIER, SECOND);
    }
}
