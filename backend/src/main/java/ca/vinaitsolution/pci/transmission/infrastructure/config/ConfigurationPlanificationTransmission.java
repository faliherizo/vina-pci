package ca.vinaitsolution.pci.transmission.infrastructure.config;

import ca.vinaitsolution.pci.locataire.application.port.RepertoireLocatairesActifs;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.DistribuerTransmissionsGestionnaire;
import ca.vinaitsolution.pci.transmission.infrastructure.planification.adaptateur.DistributionPlanifieeAdaptateur;
import ca.vinaitsolution.pci.transmission.infrastructure.proprietes.ProprietesTransmission;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Distribution planifiée des transmissions à la cadence {@code pci.transmission.intervalle} ; coupée par {@code distribution-active: false}. */
@Configuration
@EnableScheduling
@ConditionalOnBooleanProperty("pci.transmission.distribution-active")
public class ConfigurationPlanificationTransmission implements SchedulingConfigurer {

    private final DistributionPlanifieeAdaptateur distribution;
    private final ProprietesTransmission proprietes;

    public ConfigurationPlanificationTransmission(RepertoireLocatairesActifs locataires, DistribuerTransmissionsGestionnaire distribution,
                                                  PlatformTransactionManager transactions, ProprietesTransmission proprietes) {
        this.distribution = new DistributionPlanifieeAdaptateur(locataires, distribution, new TransactionTemplate(transactions));
        this.proprietes = proprietes;
    }

    @Override
    public void configureTasks(ScheduledTaskRegistrar registre) {
        registre.addFixedDelayTask(distribution::distribuer, proprietes.intervalle());
    }

    @Bean
    public DistributionPlanifieeAdaptateur distributionPlanifiee() {
        return distribution;
    }
}
