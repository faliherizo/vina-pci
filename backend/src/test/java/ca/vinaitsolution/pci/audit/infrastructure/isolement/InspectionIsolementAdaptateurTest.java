package ca.vinaitsolution.pci.audit.infrastructure.isolement;

import ca.vinaitsolution.pci.audit.infrastructure.isolement.adaptateur.InspectionIsolementAdaptateur;
import ca.vinaitsolution.pci.commun.infrastructure.sgbd.CatalogueIsolement;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Attestation d'isolement (MT-09 c) : un rôle qui contourne la RLS est signalé tel quel, jamais masqué. */
class InspectionIsolementAdaptateurTest {

    @Test
    void doitSignalerUnRoleQuiContourneLaRls() {
        // Arrange
        CatalogueIsolement catalogue = mock(CatalogueIsolement.class);
        when(catalogue.roleContourne()).thenReturn(true);

        // Act
        boolean contourne = new InspectionIsolementAdaptateur(catalogue).roleContourneLaRls();

        // Assert
        assertThat(contourne).isTrue();
    }
}
