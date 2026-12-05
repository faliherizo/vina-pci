package ca.vinaitsolution.pci.patient.infrastructure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.journal.ContexteJournal;
import ca.vinaitsolution.pci.patient.application.commande.gestionnaire.ChiffrerNomsEnClairGestionnaire;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.doublure.ChiffrementNomsFactice;
import ca.vinaitsolution.pci.patient.doublure.NomsEnClairMemoire;
import ca.vinaitsolution.pci.patient.infrastructure.config.ConfigurationPlanificationPatient;
import ca.vinaitsolution.pci.patient.infrastructure.planification.adaptateur.ChiffrementNomsPlanifieAdaptateur;
import ca.vinaitsolution.pci.patient.infrastructure.proprietes.ProprietesChiffrementNoms;
import ca.vinaitsolution.pci.support.JournalCapture;
import ch.qos.logback.classic.Level;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Chiffrement planifié des noms en clair (ADR 0040) : tous les tenants actifs, lot après lot, échecs isolés ; cadence. */
class ChiffrementNomsPlanifieTest {

    private final LocataireId premier = new LocataireId(UUID.randomUUID());
    private final LocataireId second = new LocataireId(UUID.randomUUID());
    private final NomsEnClairMemoire enClair = new NomsEnClairMemoire()
            .avec(premier, new PatientId(UUID.randomUUID()), new NomPatient("Côté", "Ève"))
            .avec(premier, new PatientId(UUID.randomUUID()), new NomPatient("Roy", "Paul"))
            .avec(premier, new PatientId(UUID.randomUUID()), new NomPatient("Gagnon", "Luc"))
            .avec(second, new PatientId(UUID.randomUUID()), new NomPatient("Tremblay", "Jeanne"));
    private final ChiffrerNomsEnClairGestionnaire gestionnaire = new ChiffrerNomsEnClairGestionnaire(enClair,
            new ChiffrementNomsFactice());
    private final TransactionsComptees transactions = new TransactionsComptees();

    /** Gestionnaire de transactions qui compte les validations. */
    private static final class TransactionsComptees implements PlatformTransactionManager {

        private int validees;

        @Override
        public TransactionStatus getTransaction(TransactionDefinition definition) {
            return new SimpleTransactionStatus();
        }

        @Override
        public void commit(TransactionStatus status) {
            validees++;
        }

        @Override
        public void rollback(TransactionStatus status) {
            validees--;
        }
    }

    /** Gestionnaire de transactions dont la base est indisponible. */
    private static final class BaseIndisponible implements PlatformTransactionManager {

        @Override
        public TransactionStatus getTransaction(TransactionDefinition definition) {
            throw new DataAccessResourceFailureException("base indisponible");
        }

        @Override
        public void commit(TransactionStatus status) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void rollback(TransactionStatus status) {
            throw new UnsupportedOperationException();
        }
    }

    @Test
    void doitChiffrerTousLesNomsDeChaqueTenantDeToutesLesPagesLotParLot() {
        // Arrange
        ChiffrementNomsPlanifieAdaptateur planifie = new ChiffrementNomsPlanifieAdaptateur(pagination -> new Page<>(List.of(
                (pagination.page() == 1 ? premier : second).valeur().toString()), pagination.page(), 1, 2), gestionnaire,
                new TransactionTemplate(transactions), 2);

        // Act
        planifie.chiffrer();

        // Assert
        assertThat(enClair.proteges()).hasSize(4);
        assertThat(enClair.lot(premier, 10)).isEmpty();
        assertThat(transactions.validees).isEqualTo(3);
    }

    @Test
    void doitServirLesTenantsSuivantsApresUnEchecImprevuEtLeJournaliserAvecSonTenant() {
        // Arrange
        ChiffrementNomsPlanifieAdaptateur planifie = new ChiffrementNomsPlanifieAdaptateur(pagination -> new Page<>(
                List.of("pas-un-identifiant", second.valeur().toString()), 1, Pagination.TAILLE_MAXIMALE, 2), gestionnaire,
                new TransactionTemplate(transactions), 10);
        JournalCapture capture = JournalCapture.de(ChiffrementNomsPlanifieAdaptateur.class);

        // Act
        planifie.chiffrer();

        // Assert
        capture.close();
        assertThat(enClair.lot(second, 10)).isEmpty();
        assertThat(capture.lignes()).singleElement().satisfies(ligne -> {
            assertThat(ligne.getLevel()).isEqualTo(Level.ERROR);
            assertThat(ligne.getFormattedMessage())
                    .isEqualTo("Chiffrement des noms en échec pour ce tenant : IllegalArgumentException");
            assertThat(ligne.getThrowableProxy()).isNull();
            assertThat(ligne.getMDCPropertyMap()).containsEntry(ContexteJournal.LOCATAIRE, "pas-un-identifiant");
        });
    }

    @Test
    void doitJournaliserEnAvertissementUneBaseIndisponible() {
        // Arrange
        ChiffrementNomsPlanifieAdaptateur planifie = new ChiffrementNomsPlanifieAdaptateur(pagination -> new Page<>(
                List.of(premier.valeur().toString()), 1, 1, 1), gestionnaire, new TransactionTemplate(new BaseIndisponible()), 10);
        JournalCapture capture = JournalCapture.de(ChiffrementNomsPlanifieAdaptateur.class);

        // Act
        planifie.chiffrer();

        // Assert
        capture.close();
        assertThat(capture.lignes()).singleElement().satisfies(ligne -> {
            assertThat(ligne.getLevel()).isEqualTo(Level.WARN);
            assertThat(ligne.getFormattedMessage())
                    .isEqualTo("Chiffrement des noms interrompu pour ce tenant : DataAccessResourceFailureException");
        });
    }

    @Test
    void doitPlanifierLeChiffrementALaCadenceConfiguree() {
        // Arrange
        ConfigurationPlanificationPatient configuration = new ConfigurationPlanificationPatient(
                pagination -> new Page<>(List.of(), 1, 1, 0), gestionnaire, transactions,
                new ProprietesChiffrementNoms(true, Duration.ofMinutes(30), 100));
        ScheduledTaskRegistrar registre = new ScheduledTaskRegistrar();

        // Act
        configuration.configureTasks(registre);

        // Assert
        assertThat(registre.getFixedDelayTaskList()).singleElement()
                .satisfies(tache -> assertThat(tache.getIntervalDuration()).isEqualTo(Duration.ofMinutes(30)));
        assertThat(configuration.chiffrementNomsPlanifie()).isNotNull();
    }

    @Test
    void doitAppliquerLaCadenceEtLeLotParDefaut() {
        // Act
        ProprietesChiffrementNoms proprietes = new ProprietesChiffrementNoms(false, null, null);

        // Assert
        assertThat(proprietes.intervalle()).isEqualTo(Duration.ofHours(1));
        assertThat(proprietes.lot()).isEqualTo(500);
    }
}
