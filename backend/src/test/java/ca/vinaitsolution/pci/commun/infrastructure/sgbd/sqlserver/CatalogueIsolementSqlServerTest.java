package ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver;

import ca.vinaitsolution.pci.commun.infrastructure.sgbd.CatalogueIsolement;
import ca.vinaitsolution.pci.support.BaseSqlServer;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Catalogue SQL Server lu sous le login applicatif réel (ADR 0067) : chaque table portant {@code locataire_id} est filtrée et bloquée
 * par une politique activée ; le login applicatif ne contourne pas les politiques, le propriétaire de la base, lui, le peut.
 */
class CatalogueIsolementSqlServerTest extends IntegrationSqlServer {

    @Autowired
    private CatalogueIsolement catalogue;

    @Test
    void doitDecrireChaqueTableDuTenantCommeIsolee() {
        // Act
        List<CatalogueIsolement.Table> tables = catalogue.tables();

        // Assert
        assertThat(tables).extracting(CatalogueIsolement.Table::nom).contains("patient.patient", "audit.consultation_sensible");
        assertThat(tables).allSatisfy(table -> assertThat(table.active() && table.forcee() && table.politique()).as(table.nom()).isTrue());
        assertThat(tables).filteredOn(table -> table.nom().equals("audit.consultation_sensible")).singleElement()
                .extracting(CatalogueIsolement.Table::suppression).isEqualTo(false);
    }

    @Test
    void doitDistinguerLeLoginApplicatifDuProprietaireDeLaBase() {
        // Arrange
        CatalogueIsolement proprietaire = new CatalogueIsolementSqlServer(JdbcClient.create(BaseSqlServer.proprietaire()));

        // Act
        boolean applicatifContourne = catalogue.roleContourne();

        // Assert
        assertThat(applicatifContourne).isFalse();
        assertThat(proprietaire.roleContourne()).isTrue();
    }
}
