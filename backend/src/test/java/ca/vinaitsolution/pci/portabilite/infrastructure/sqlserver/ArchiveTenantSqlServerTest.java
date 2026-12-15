package ca.vinaitsolution.pci.portabilite.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.domaine.port.NotificationRepository;
import ca.vinaitsolution.pci.notification.doublure.NotificationFabrique;
import ca.vinaitsolution.pci.portabilite.infrastructure.archive.adaptateur.ArchiveTenantZipAdaptateur;
import ca.vinaitsolution.pci.portabilite.support.TenantExporte;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Archive du tenant sur SQL Server (ST-70 d, ADR 0016) : catalogue normalisé lu sans schéma système, un CSV par table dans un
 * instantané {@code SNAPSHOT}, aucune ligne d'un autre tenant. Le parcours complet par l'API (patients, identifiants en clair) est
 * éprouvé sur PostgreSQL.
 */
class ArchiveTenantSqlServerTest extends IntegrationSqlServer {

    @Autowired
    private ArchiveTenantZipAdaptateur archive;

    @Autowired
    private NotificationRepository notifications;

    @Autowired
    private JsonMapper json;

    @Test
    void doitLireLesTablesDuTenantDansLeCatalogueNormalise() {
        // Act
        List<String> tables = archive.tables();

        // Assert
        assertThat(tables).contains("patient.patient", "notification.notification", "retention.purge", "archive.document")
                .noneMatch(table -> table.startsWith("dbo.") || table.startsWith("sys.") || table.startsWith("locataire."));
    }

    @Test
    void doitExporterLesSeulesLignesDuTenant() throws Exception {
        // Arrange
        LocataireId tenant = new LocataireId(UUID.randomUUID());
        notifications.ajouter(NotificationFabrique.preparee(tenant, "tenant@exemple.ca", NotificationFabrique.MAINTENANT));
        notifications.ajouter(NotificationFabrique.preparee(new LocataireId(UUID.randomUUID()), "autre@exemple.ca",
                NotificationFabrique.MAINTENANT));
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();

        // Act
        archive.ecrire(tenant, sortie);

        // Assert
        Map<String, byte[]> fichiers = TenantExporte.fichiers(sortie.toByteArray());
        assertThat(new String(fichiers.get("notification.notification.csv"), StandardCharsets.UTF_8))
                .startsWith("locataire_id,id,type,destinataire,statut,tentatives,motif,preparee,traitee\r\n")
                .contains("tenant@exemple.ca").doesNotContain("autre@exemple.ca");
        JsonNode manifeste = json.readTree(fichiers.get("manifeste.json"));
        assertThat(manifeste.get("tenant").asString()).isEqualTo(tenant.valeur().toString());
    }
}
