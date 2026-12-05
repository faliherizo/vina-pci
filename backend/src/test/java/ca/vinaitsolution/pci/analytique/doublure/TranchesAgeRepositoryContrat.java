package ca.vinaitsolution.pci.analytique.doublure;

import ca.vinaitsolution.pci.analytique.domaine.port.TranchesAgeRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.TranchesAge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat du port des tranches d'âge (ST-36 b), exécuté contre la doublure et contre PostgreSQL (LSP) : aucune, remplacement, tenant. */
public interface TranchesAgeRepositoryContrat {

    TranchesAgeRepository tranches();

    @Test
    default void doitNeRienRendreAvantLaPremiereDefinition() {
        // Act
        Optional<TranchesAge> lues = tranches().charger(new LocataireId(UUID.randomUUID()));

        // Assert
        assertThat(lues).isEmpty();
    }

    @Test
    default void doitRemplacerLesBornesDuTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        tranches().enregistrer(locataire, new TranchesAge(List.of(0, 18, 65)));

        // Act
        tranches().enregistrer(locataire, new TranchesAge(List.of(0, 1, 18, 75)));

        // Assert
        assertThat(tranches().charger(locataire)).contains(new TranchesAge(List.of(0, 1, 18, 75)));
    }

    @Test
    default void doitDecalerLesBornesSansHeurterLUnicite() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        tranches().enregistrer(locataire, new TranchesAge(List.of(0, 18, 65)));

        // Act
        tranches().enregistrer(locataire, new TranchesAge(List.of(18, 65)));

        // Assert
        assertThat(tranches().charger(locataire)).contains(new TranchesAge(List.of(18, 65)));
    }

    @Test
    default void doitIsolerLesBornesDuTenant() {
        // Arrange
        tranches().enregistrer(new LocataireId(UUID.randomUUID()), new TranchesAge(List.of(0, 18)));

        // Act
        Optional<TranchesAge> autreTenant = tranches().charger(new LocataireId(UUID.randomUUID()));

        // Assert
        assertThat(autreTenant).isEmpty();
    }
}
