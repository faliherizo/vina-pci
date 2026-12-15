package ca.vinaitsolution.pci.retention.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.retention.application.port.ArchiveLecture;
import ca.vinaitsolution.pci.retention.application.port.Archivage;
import ca.vinaitsolution.pci.retention.application.vue.ContenuArchiveVue;
import ca.vinaitsolution.pci.retention.application.vue.DocumentArchiveVue;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Procédures {@code retention.archiver} et {@code retention.disposer} (ADR 0031) sur SQL Server (ST-70 d) : mêmes garanties que sur
 * PostgreSQL ; le contenu archivé est le JSON de la ligne ({@code FOR JSON}), lu par Spring Data.
 */
class ArchivageSqlServerTest extends IntegrationSqlServer {

    private static final Instant LIMITE = Instant.parse("2025-11-12T00:00:00Z");

    private final UUID locataire = UUID.randomUUID();
    private final UUID autre = UUID.randomUUID();

    @Autowired
    private Archivage archivage;

    @Autowired
    private ArchiveLecture archive;

    @Test
    void doitArchiverLesSejoursSortisAvantLaLimiteAvecLeursMouvements() {
        // Arrange
        UUID ancien = sejour(locataire, "2024-01-10 08:00", "2024-01-20 10:00");
        sejour(locataire, "2025-12-01 08:00", "2025-12-05 10:00");
        sejour(locataire, "2024-01-10 08:00", null);
        sejour(autre, "2024-01-10 08:00", "2024-01-20 10:00");

        // Act
        int archivees = archivage.archiver(new LocataireId(locataire), "SEJOURS_CLOS", LIMITE, 1000);

        // Assert
        assertThat(archivees).isEqualTo(1);
        assertThat(compter("parcours.sejour", locataire)).isEqualTo(2);
        assertThat(compter("parcours.mouvement", locataire)).isEqualTo(2);
        assertThat(compter("parcours.sejour", autre)).isEqualTo(1);
        Page<DocumentArchiveVue> page = archive.lister(new LocataireId(locataire), Optional.of("SEJOURS_CLOS"), new Pagination(1, 20));
        assertThat(page.elements()).singleElement().satisfies(document -> {
            assertThat(document.sourceId()).isEqualTo(ancien);
            assertThat(document.famille()).isEqualTo("CLINIQUE");
        });
        assertThat(archive.contenu(new LocataireId(locataire), page.elements().getFirst().id().toString())).get()
                .extracting(ContenuArchiveVue::contenu).asString().contains("\"mouvements\"").contains("\"ADMISSION\"");
    }

    @Test
    void doitArchiverLesTracesTermineesEtNeRienMontrerAUnAutreTenant() {
        // Arrange
        consultation(locataire, "2024-01-10T10:00:00Z");

        // Act
        int archivees = archivage.archiver(new LocataireId(locataire), "CONSULTATIONS_SENSIBLES", LIMITE, 1000);

        // Assert
        assertThat(archivees).isEqualTo(1);
        assertThat(archive.lister(new LocataireId(locataire), Optional.empty(), new Pagination(1, 20)).total()).isEqualTo(1);
        assertThat(archive.lister(new LocataireId(autre), Optional.empty(), new Pagination(1, 20)).total()).isZero();
        assertThat(archive.lister(new LocataireId(locataire), Optional.of("SEJOURS_CLOS"), new Pagination(1, 20)).total()).isZero();
    }

    @Test
    void doitDetruireLesArchivesEchuesDeLaCategorieSeulement() {
        // Arrange
        sejour(locataire, "2024-01-10 08:00", "2024-01-20 10:00");
        consultation(locataire, "2024-01-10T10:00:00Z");
        archivage.archiver(new LocataireId(locataire), "SEJOURS_CLOS", LIMITE, 1000);
        archivage.archiver(new LocataireId(locataire), "CONSULTATIONS_SENSIBLES", LIMITE, 1000);

        // Act
        int detruites = archivage.disposer(new LocataireId(locataire), "SEJOURS_CLOS", Instant.now().plusSeconds(60), 1000);

        // Assert
        assertThat(detruites).isEqualTo(1);
        assertThat(archive.lister(new LocataireId(locataire), Optional.empty(), new Pagination(1, 20)).elements())
                .singleElement().extracting(DocumentArchiveVue::categorie).isEqualTo("CONSULTATIONS_SENSIBLES");
    }

    @Test
    void doitArchiverLesMessagesEtLesNotificationsTermines() {
        // Arrange
        UUID connecteur = UUID.randomUUID();
        enTenant(locataire, jdbc -> jdbc.sql("INSERT INTO integration.connecteur (locataire_id, id, code, nom, systeme_source, installation_id, type_dossier, "
                + "actif) VALUES (?, ?, 'ADT', 'ADT', 'CLINIBASE', ?, 'DOSSIER', 1)").params(locataire, connecteur, UUID.randomUUID()).update());
        enTenant(locataire, jdbc -> jdbc.sql("INSERT INTO integration.message (locataire_id, id, connecteur_id, controle, evenement, statut, recu_le) "
                + "VALUES (?, ?, ?, 'C-1', 'A01', 'TRAITE', '2024-01-10T10:00:00Z')").params(locataire, UUID.randomUUID(), connecteur).update());
        enTenant(locataire, jdbc -> jdbc.sql("INSERT INTO notification.notification (locataire_id, id, type, destinataire, statut, tentatives, preparee) "
                + "VALUES (?, ?, 'ALERTE_PORTEUR', 'x@exemple.ca', 'ENVOYEE', 1, '2024-01-10T10:00:00Z')").params(locataire, UUID.randomUUID()).update());

        // Act
        int messages = archivage.archiver(new LocataireId(locataire), "TRACES_MESSAGES", LIMITE, 1000);

        // Assert
        assertThat(messages).isEqualTo(1);
        assertThat(archivage.archiver(new LocataireId(locataire), "NOTIFICATIONS", LIMITE, 1000)).isEqualTo(1);
        assertThat(compter("integration.message", locataire)).isZero();
        assertThat(compter("notification.notification", locataire)).isZero();
    }

    @Test
    void doitRefuserUneCategorieHorsListeBlanche() {
        // Act & Assert
        assertThatExceptionOfType(DataAccessException.class)
                .isThrownBy(() -> archivage.archiver(new LocataireId(locataire), "PATIENTS", LIMITE, 1000));
    }

    @Test
    void doitRefuserDeDisposerDUneCategorieHorsListeBlanche() {
        // Act & Assert
        assertThatExceptionOfType(DataAccessException.class)
                .isThrownBy(() -> archivage.disposer(new LocataireId(locataire), "PATIENTS", LIMITE, 1000));
    }

    @Test
    void doitRendreVideUnDocumentInconnu() {
        // Act
        Optional<ContenuArchiveVue> contenu = archive.contenu(new LocataireId(locataire), UUID.randomUUID().toString());

        // Assert
        assertThat(contenu).isEmpty();
    }

    private UUID sejour(UUID tenant, String admission, String sortie) {
        UUID id = UUID.randomUUID();
        enTenant(tenant, jdbc -> jdbc.sql("INSERT INTO parcours.sejour (locataire_id, id, patient_id, installation_id, numero_visite, admis_le, sorti_le) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)").params(tenant, id, UUID.randomUUID(), UUID.randomUUID(),
                "V-" + id.toString().substring(0, 8), admission, sortie).update());
        enTenant(tenant, jdbc -> jdbc.sql("INSERT INTO parcours.mouvement (locataire_id, sejour_id, rang, unite_id, debut, nature) "
                + "VALUES (?, ?, 1, ?, ?, 'ADMISSION')").params(tenant, id, UUID.randomUUID(), admission).update());
        return id;
    }

    private void consultation(UUID tenant, String horodatage) {
        enTenant(tenant, jdbc -> jdbc.sql("INSERT INTO audit.consultation_sensible (locataire_id, id, acteur, nature, patient_id, element_id, horodatage) "
                + "VALUES (?, ?, 'archiviste', 'DEMASQUAGE_IDENTIFIANT', ?, ?, ?)").params(tenant, UUID.randomUUID(),
                UUID.randomUUID(), UUID.randomUUID(), horodatage).update());
    }

    private long compter(String table, UUID tenant) {
        return enTenant(tenant, jdbc -> jdbc.sql("SELECT count(*) FROM " + table + " WHERE locataire_id = ?").param(tenant).query(Long.class).single());
    }
}
