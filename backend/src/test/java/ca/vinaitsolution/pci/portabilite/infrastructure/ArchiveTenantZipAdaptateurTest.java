package ca.vinaitsolution.pci.portabilite.infrastructure;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.sgbd.InstantaneLecture;
import ca.vinaitsolution.pci.patient.application.port.IdentifiantsEnClair;
import ca.vinaitsolution.pci.patient.application.vue.IdentifiantEnClairVue;
import ca.vinaitsolution.pci.portabilite.infrastructure.archive.adaptateur.ArchiveTenantZipAdaptateur;
import ca.vinaitsolution.pci.portabilite.support.TenantExporte;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Archive du tenant sur PostgreSQL réel (ADR 0016) : toute table à {@code locataire_id} exportée ou exclue nommément (CA-T), identifiants
 * en clair sans colonne chiffrée (CA-2), aucune ligne d'un autre tenant, empreintes du manifeste exactes (CA-1).
 */
class ArchiveTenantZipAdaptateurTest extends IntegrationPostgres {

    private static final String NAM = "TREJ85041299";

    @Autowired
    private ArchiveTenantZipAdaptateur archive;

    @Autowired
    private JsonMapper json;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private InstantaneLecture instantane;

    @Autowired
    private PorteeLocataire portee;

    @Autowired
    private Horloge horloge;

    @Test
    void doitCouvrirToutesLesTablesDuTenantDuCatalogue() {
        // Arrange
        List<String> catalogue = proprietaire().sql("SELECT DISTINCT c.table_schema || '.' || c.table_name FROM information_schema.columns c "
                + "JOIN information_schema.tables t ON t.table_schema = c.table_schema AND t.table_name = c.table_name "
                + "WHERE c.column_name = 'locataire_id' AND t.table_type = 'BASE TABLE' AND c.table_schema NOT IN ('public', 'locataire')")
                .query(String.class).list();

        // Act
        List<String> exportees = archive.tables();

        // Assert
        TreeSet<String> couvertes = new TreeSet<>(exportees);
        couvertes.addAll(ArchiveTenantZipAdaptateur.EXCLUSIONS.keySet());
        assertThat(couvertes).containsAll(catalogue).contains("patient.patient", "notification.notification", "retention.purge");
    }

    @Test
    void doitRemettreLesDonneesDuTenantSeulementAvecLesIdentifiantsEnClair() throws Exception {
        // Arrange
        TenantExporte tenant = TenantExporte.preparer(mvc, UUID.randomUUID(), NAM);
        TenantExporte autre = TenantExporte.preparer(mvc, UUID.randomUUID(), "AUTR90010199");
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();

        // Act
        archive.ecrire(new LocataireId(tenant.locataire()), sortie);

        // Assert
        Map<String, byte[]> fichiers = TenantExporte.fichiers(sortie.toByteArray());
        String patients = new String(fichiers.get("patient.patient.csv"), java.nio.charset.StandardCharsets.UTF_8);
        String identifiants = new String(fichiers.get("patient.identifiant_patient.csv"), java.nio.charset.StandardCharsets.UTF_8);
        assertThat(patients).contains(tenant.patient()).doesNotContain(autre.patient()).doesNotContain(autre.locataire().toString());
        byte[] empreinteNom = proprietaire().sql("SELECT empreinte_nom FROM patient.patient WHERE id = ?").param(UUID.fromString(tenant.patient()))
                .query(byte[].class).single();
        assertThat(patients).contains(Base64.getEncoder().encodeToString(empreinteNom));
        assertThat(HexFormat.of().formatHex(sortie.toByteArray())).contains("504b0506");
        assertThat(identifiants).startsWith("id,patient_id,type_identifiant_id,installation_id,valeur,cree_le\r\n").contains(NAM)
                .doesNotContain("AUTR90010199");
        assertThat(fichiers).containsKey("notification.notification.csv");
        assertThat(new String(fichiers.get("notification.notification.csv"), java.nio.charset.StandardCharsets.UTF_8))
                .startsWith("locataire_id,id,type,destinataire,statut,tentatives,motif,preparee,traitee\r\n");
        JsonNode manifeste = json.readTree(fichiers.get("manifeste.json"));
        assertThat(manifeste.get("tenant").asString()).isEqualTo(tenant.locataire().toString());
        assertThat(manifeste.get("avertissement").asString()).contains("aucune valeur n'est neutralisée");
        manifeste.get("fichiers").forEach(fichier -> assertThat(fichier.get("sha256").asString()).isEqualTo(sha256(fichiers.get(
                fichier.get("fichier").asString()))));
    }

    @Test
    void doitDemanderLeLotSuivantDesIdentifiantsApresUnLotComplet() throws Exception {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        IdentifiantsEnClair identifiants = mock(IdentifiantsEnClair.class);
        when(identifiants.suivants(eq(locataire), eq(Optional.empty()), anyInt())).thenReturn(lot(0, IdentifiantsEnClair.LOT_MAXIMAL));
        when(identifiants.suivants(eq(locataire), eq(Optional.of("i-999")), anyInt())).thenReturn(lot(IdentifiantsEnClair.LOT_MAXIMAL, 1));
        when(identifiants.suivants(eq(locataire), eq(Optional.of("i-1000")), anyInt())).thenReturn(List.of());
        ArchiveTenantZipAdaptateur partielle = new ArchiveTenantZipAdaptateur(jdbc, instantane,
                new ArchiveTenantZipAdaptateur.Dependances(portee, identifiants, horloge, json));
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();

        // Act
        partielle.ecrire(locataire, sortie);

        // Assert
        String exportes = new String(TenantExporte.fichiers(sortie.toByteArray()).get("patient.identifiant_patient.csv"),
                StandardCharsets.UTF_8);
        assertThat(exportes.split("\r\n")).hasSize(1 + IdentifiantsEnClair.LOT_MAXIMAL + 1).contains("i-0,p,t,,v,1970-01-01T00:00:00Z")
                .contains("i-1000,p,t,,v,1970-01-01T00:00:00Z");
    }

    private static List<IdentifiantEnClairVue> lot(int premier, int taille) {
        return IntStream.range(premier, premier + taille)
                .mapToObj(rang -> new IdentifiantEnClairVue("i-" + rang, "p", "t", Optional.empty(), "v", Instant.EPOCH)).toList();
    }

    private static String sha256(byte[] contenu) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(contenu));
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
