package ca.vinaitsolution.pci.commun.infrastructure.sgbd.postgresql;

import ca.vinaitsolution.pci.commun.infrastructure.sgbd.CatalogueIsolement;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Catalogue PostgreSQL lu sous le rôle applicatif réel (ADR 0004) : chaque table portant {@code locataire_id} a sa RLS activée,
 * forcée et munie d'une politique ; le journal de consultation n'admet pas la suppression, d'autres tables oui ; le rôle ne contourne pas la RLS.
 */
class CatalogueIsolementPostgresqlTest extends IntegrationPostgres {

    @Autowired
    private CatalogueIsolement catalogue;

    @Test
    void doitDecrireChaqueTableDuTenantCommeIsolee() {
        // Act
        List<CatalogueIsolement.Table> tables = catalogue.tables();

        // Assert
        assertThat(tables).extracting(CatalogueIsolement.Table::nom).contains("patient.patient", "audit.consultation_sensible")
                .isSorted().doesNotContain("public.databasechangelog");
        assertThat(tables).allSatisfy(table -> assertThat(table.active() && table.forcee() && table.politique()).as(table.nom()).isTrue());
        assertThat(tables).filteredOn(table -> table.nom().equals("audit.consultation_sensible")).singleElement()
                .extracting(CatalogueIsolement.Table::suppression).isEqualTo(false);
        assertThat(tables).extracting(CatalogueIsolement.Table::suppression).contains(true);
    }

    @Test
    void doitConstaterQueLeRoleApplicatifNeContournePasLaRls() {
        // Act
        boolean contourne = catalogue.roleContourne();

        // Assert
        assertThat(contourne).isFalse();
        assertThat(new CatalogueIsolementPostgresql(proprietaire()).roleContourne()).isTrue();
    }
}
