package ca.vinaitsolution.pci.audit.infrastructure.sqlserver;

import ca.vinaitsolution.pci.audit.application.port.InspectionIsolement;
import ca.vinaitsolution.pci.audit.application.vue.TableIsolementVue;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Attestation d'isolement lue dans le catalogue SQL Server avec le login applicatif (MT-09 c, règle 2 ; ST-70 c) : chaque table
 * portant {@code locataire_id} est filtrée et bloquée par une politique activée, et le login ne peut pas la désactiver.
 */
class InspectionIsolementSqlServerTest extends IntegrationSqlServer {

    @Autowired
    private InspectionIsolement inspection;

    @Test
    void doitConstaterQueChaqueTableDuTenantEstIsolee() {
        // Act
        List<TableIsolementVue> tables = inspection.tables();

        // Assert
        assertThat(tables).extracting(TableIsolementVue::table)
                .contains("audit.consultation_sensible", "organisation.installation", "referentiel.catalogue");
        assertThat(tables).allSatisfy(table -> assertThat(table.estIsolee()).as(table.table()).isTrue());
        assertThat(tables).filteredOn(table -> table.table().equals("audit.consultation_sensible"))
                .singleElement().extracting(TableIsolementVue::suppression).isEqualTo(false);
        assertThat(tables).filteredOn(table -> table.table().equals("referentiel.designation_catalogue"))
                .singleElement().extracting(TableIsolementVue::suppression).isEqualTo(true);
    }

    @Test
    void doitConstaterQueLeLoginApplicatifNePeutPasDesactiverLesPolitiques() {
        // Act
        boolean contourne = inspection.roleContourneLaRls();

        // Assert
        assertThat(contourne).isFalse();
    }
}
