package ca.vinaitsolution.pci.transmission.infrastructure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.support.JournalCapture;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.DistribuerTransmissionsGestionnaire;
import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.doublure.PatientsFixes;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargeTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PatientTransmis;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionMemoire;
import ca.vinaitsolution.pci.transmission.infrastructure.canal.adaptateur.CanalSiSpinAdaptateur;
import ca.vinaitsolution.pci.transmission.infrastructure.config.ConfigurationPlanificationTransmission;
import ca.vinaitsolution.pci.transmission.infrastructure.planification.adaptateur.DistributionPlanifieeAdaptateur;
import ca.vinaitsolution.pci.transmission.infrastructure.proprietes.ProprietesSiSpin;
import ca.vinaitsolution.pci.transmission.infrastructure.proprietes.ProprietesTransmission;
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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.MAINTENANT;
import static org.assertj.core.api.Assertions.assertThat;

/** Canal SI-SPIN non configuré (Q-07), distribution planifiée tenant par tenant avec isolation des échecs, cadence configurée. */
class TransmissionInfrastructureTest {

    private final List<String> servis = new ArrayList<>();
    private final TransmissionMemoire memoire = new TransmissionMemoire();
    private final DistribuerTransmissionsGestionnaire distribution = new DistribuerTransmissionsGestionnaire(memoire, new CanalTransmission() {

        @Override
        public boolean estConfiguree(String destination) {
            return true;
        }

        @Override
        public Resultat envoyer(String destination, ChargeTransmission charge, PatientTransmis patient) {
            servis.add(charge.cas().toString());
            return new Resultat(Issue.ACCEPTEE, java.util.Optional.empty());
        }
    }, new PatientsFixes(), new DistribuerTransmissionsGestionnaire.Services(TransmissionFabrique.horloge(), evenement -> { }));

    /** Gestionnaire de transactions sans base, ou indisponible. */
    private record Transactions(boolean estIndisponible) implements PlatformTransactionManager {

        @Override
        public TransactionStatus getTransaction(TransactionDefinition definition) {
            if (estIndisponible) {
                throw new DataAccessResourceFailureException("base indisponible");
            }
            return new SimpleTransactionStatus();
        }

        @Override
        public void commit(TransactionStatus status) {
        }

        @Override
        public void rollback(TransactionStatus status) {
        }
    }

    @Test
    void doitDeclarerLaDestinationSiSpinNonConfiguree() {
        // Act
        CanalTransmission.Resultat resultat = new CanalSiSpinAdaptateur(new ProprietesSiSpin("", null, null, null, null))
                .envoyer("SI_SPIN", TransmissionFabrique.charge(UUID.randomUUID(), UUID.randomUUID()), PatientsFixes.PATIENT_TRANSMIS);

        // Assert
        assertThat(resultat.issue()).isEqualTo(CanalTransmission.Issue.NON_CONFIGUREE);
        assertThat(new ProprietesTransmission(false, null).intervalle()).isEqualTo(Duration.ofMinutes(1));
    }

    @Test
    void doitServirChaqueTenantMemeApresUnEchecEtJournaliserLEchec() {
        // Arrange
        LocataireId tenant = new LocataireId(UUID.randomUUID());
        memoire.ajouter(TransmissionFabrique.preparee(tenant, MAINTENANT.minusSeconds(60)));
        DistributionPlanifieeAdaptateur planifiee = new DistributionPlanifieeAdaptateur(pagination -> new Page<>(List.of(pagination.page() == 1
                ? "pas-un-identifiant" : tenant.valeur().toString()), pagination.page(), 1, 2), distribution,
                new TransactionTemplate(new Transactions(false)));
        JournalCapture capture = JournalCapture.de(DistributionPlanifieeAdaptateur.class);

        // Act
        planifiee.distribuer();

        // Assert
        capture.close();
        assertThat(servis).hasSize(1);
        assertThat(capture.lignes()).singleElement().satisfies(ligne -> assertThat(ligne.getLevel()).isEqualTo(Level.ERROR));
    }

    @Test
    void doitJournaliserEnAvertissementUneBaseIndisponible() {
        // Arrange
        DistributionPlanifieeAdaptateur planifiee = new DistributionPlanifieeAdaptateur(pagination -> new Page<>(List.of(UUID.randomUUID().toString()),
                1, 1, 1), distribution, new TransactionTemplate(new Transactions(true)));
        JournalCapture capture = JournalCapture.de(DistributionPlanifieeAdaptateur.class);

        // Act
        planifiee.distribuer();

        // Assert
        capture.close();
        assertThat(capture.lignes()).singleElement().satisfies(ligne -> assertThat(ligne.getLevel()).isEqualTo(Level.WARN));
    }

    @Test
    void doitPlanifierLaDistributionALaCadenceConfiguree() {
        // Arrange
        ConfigurationPlanificationTransmission configuration = new ConfigurationPlanificationTransmission(pagination -> new Page<>(List.of(), 1, 1, 0),
                distribution, new Transactions(false), new ProprietesTransmission(true, Duration.ofMinutes(5)));
        ScheduledTaskRegistrar registre = new ScheduledTaskRegistrar();

        // Act
        configuration.configureTasks(registre);

        // Assert
        assertThat(registre.getFixedDelayTaskList()).singleElement()
                .satisfies(tache -> assertThat(tache.getIntervalDuration()).isEqualTo(Duration.ofMinutes(5)));
        assertThat(configuration.distributionPlanifiee()).isNotNull();
    }
}
