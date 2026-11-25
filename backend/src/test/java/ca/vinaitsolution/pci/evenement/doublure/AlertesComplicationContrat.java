package ca.vinaitsolution.pci.evenement.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.domaine.entite.AlertesComplication;
import ca.vinaitsolution.pci.evenement.domaine.port.AlertesComplicationRepository;
import ca.vinaitsolution.pci.evenement.domaine.valeur.FormulaireId;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat de la désignation, exécuté contre la doublure et contre Spring Data JPA (LSP, ADR 0009). */
public interface AlertesComplicationContrat {

    AlertesComplicationRepository alertes();

    @Test
    default void doitRemplacerLaDesignationDuTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        FormulaireId premier = new FormulaireId(UUID.randomUUID());
        FormulaireId second = new FormulaireId(UUID.randomUUID());
        alertes().enregistrer(new AlertesComplication(locataire, Set.of(new FormulaireId(UUID.randomUUID()))));

        // Act
        alertes().enregistrer(new AlertesComplication(locataire, Set.of(premier, second)));

        // Assert
        assertThat(alertes().charger(locataire).formulaires()).containsExactlyInAnyOrder(premier, second);
        assertThat(alertes().charger(new LocataireId(UUID.randomUUID())).formulaires()).isEmpty();
    }
}
