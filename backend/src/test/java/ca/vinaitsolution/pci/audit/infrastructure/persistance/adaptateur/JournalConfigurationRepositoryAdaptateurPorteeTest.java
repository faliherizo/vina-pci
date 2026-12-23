package ca.vinaitsolution.pci.audit.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.audit.domaine.entite.EntreeJournalConfiguration;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.depot.EntreeJournalConfigurationDepot;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.depot.JournalConfigurationDepot;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.depot.TeteJournalConfigurationDepot;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.jpa.TeteJournalConfigurationJpa;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.mappeur.AuditPersistanceMappeur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Isolation multi-tenant (ADR 0004) : la transaction appelante a pu fixer la portée d'un autre tenant ; chaque lecture et chaque
 * écriture du journal fixe donc la portée de son propre tenant avant de toucher la base.
 */
class JournalConfigurationRepositoryAdaptateurPorteeTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.fromString("0f3c2b1a-0000-4000-8000-0000000a0d17"));

    private final TeteJournalConfigurationDepot tetes = mock(TeteJournalConfigurationDepot.class);
    private final EntreeJournalConfigurationDepot entrees = mock(EntreeJournalConfigurationDepot.class);
    private final PorteeLocataire portee = mock(PorteeLocataire.class);
    private final AuditPersistanceMappeur mappeur = mock(AuditPersistanceMappeur.class);
    private final JournalConfigurationRepositoryAdaptateur journal = new JournalConfigurationRepositoryAdaptateur(
            new JournalConfigurationDepot(tetes, entrees), portee, mappeur, mock(EntityManager.class));

    @Test
    void doitFixerLaPorteeDuTenantAvantDeLireLaDerniereVersion() {
        // Arrange
        when(entrees.derniereVersion(LOCATAIRE.valeur(), "catalogue", "pathogenes")).thenReturn(3);

        // Act
        journal.derniereVersion(LOCATAIRE, "catalogue", "pathogenes");

        // Assert
        var ordre = inOrder(portee, entrees);
        ordre.verify(portee).appliquer(LOCATAIRE);
        ordre.verify(entrees).derniereVersion(LOCATAIRE.valeur(), "catalogue", "pathogenes");
    }

    @Test
    void doitFixerLaPorteeDuTenantAvantDAjouterUneEntree() {
        // Arrange
        EntreeJournalConfiguration entree = mock(EntreeJournalConfiguration.class);
        when(entree.locataire()).thenReturn(LOCATAIRE);
        when(entree.chainage()).thenReturn(new EntreeJournalConfiguration.Chainage("a".repeat(64), "b".repeat(64)));
        when(tetes.verrouiller(LOCATAIRE.valeur())).thenReturn(Optional.of(mock(TeteJournalConfigurationJpa.class)));

        // Act
        journal.ajouter(entree);

        // Assert
        var ordre = inOrder(portee, entrees);
        ordre.verify(portee).appliquer(LOCATAIRE);
        ordre.verify(entrees).save(null);
    }
}
