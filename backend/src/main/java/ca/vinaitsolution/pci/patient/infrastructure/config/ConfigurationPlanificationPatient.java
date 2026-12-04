package ca.vinaitsolution.pci.patient.infrastructure.config;

import ca.vinaitsolution.pci.locataire.application.port.RepertoireLocatairesActifs;
import ca.vinaitsolution.pci.patient.application.commande.gestionnaire.ChiffrerNomsEnClairGestionnaire;
import ca.vinaitsolution.pci.patient.infrastructure.planification.adaptateur.ChiffrementNomsPlanifieAdaptateur;
import ca.vinaitsolution.pci.patient.infrastructure.proprietes.ProprietesChiffrementNoms;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Chiffrement planifié des noms en clair (ADR 0040) à la cadence {@code pci.patient.chiffrement-noms.intervalle}. */
@Configuration
@EnableScheduling
@ConditionalOnBooleanProperty("pci.patient.chiffrement-noms.actif")
public class ConfigurationPlanificationPatient implements SchedulingConfigurer {

    private final ChiffrementNomsPlanifieAdaptateur chiffrement;
    private final ProprietesChiffrementNoms proprietes;

    public ConfigurationPlanificationPatient(RepertoireLocatairesActifs locataires, ChiffrerNomsEnClairGestionnaire gestionnaire,
                                             PlatformTransactionManager transactions, ProprietesChiffrementNoms proprietes) {
        this.chiffrement = new ChiffrementNomsPlanifieAdaptateur(locataires, gestionnaire, new TransactionTemplate(transactions),
                proprietes.lot());
        this.proprietes = proprietes;
    }

    @Override
    public void configureTasks(ScheduledTaskRegistrar registre) {
        registre.addFixedDelayTask(chiffrement::chiffrer, proprietes.intervalle());
    }

    @Bean
    public ChiffrementNomsPlanifieAdaptateur chiffrementNomsPlanifie() {
        return chiffrement;
    }
}
