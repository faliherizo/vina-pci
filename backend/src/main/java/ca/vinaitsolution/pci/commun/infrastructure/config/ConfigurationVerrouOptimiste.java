package ca.vinaitsolution.pci.commun.infrastructure.config;

import ca.vinaitsolution.pci.commun.infrastructure.persistance.VerrouOptimiste;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.spi.BootstrapContext;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.event.service.spi.EventListenerRegistry;
import org.hibernate.event.spi.EventType;
import org.hibernate.integrator.spi.Integrator;
import org.hibernate.jpa.boot.spi.IntegratorProvider;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

/**
 * Branche {@link VerrouOptimiste} sur Hibernate (ADR 0069) : avant la fusion standard, pour qu'elle compare la version lue et non
 * celle d'une entité JPA neuve ; après chaque chargement, insertion et mise à jour, pour tenir les versions de la tentative.
 */
@Configuration(proxyBeanMethods = false)
public class ConfigurationVerrouOptimiste implements HibernatePropertiesCustomizer, Integrator {

    private final VerrouOptimiste verrou = new VerrouOptimiste();

    @Override
    public void customize(Map<String, Object> proprietes) {
        proprietes.put("hibernate.integrator_provider", (IntegratorProvider) () -> List.of(this));
    }

    @Override
    public void integrate(Metadata metadata, BootstrapContext amorce, SessionFactoryImplementor fabrique) {
        EventListenerRegistry ecouteurs = fabrique.getEventListenerRegistry();
        ecouteurs.prependListeners(EventType.MERGE, verrou);
        ecouteurs.appendListeners(EventType.POST_LOAD, verrou);
        ecouteurs.appendListeners(EventType.POST_UPDATE, verrou);
        ecouteurs.appendListeners(EventType.POST_INSERT, verrou);
    }
}
