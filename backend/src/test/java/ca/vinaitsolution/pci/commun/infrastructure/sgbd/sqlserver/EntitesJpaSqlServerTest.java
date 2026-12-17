package ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver;

import ca.vinaitsolution.pci.commun.infrastructure.config.ConfigurationDialecte;
import ca.vinaitsolution.pci.support.BaseSqlServer;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import jakarta.persistence.Entity;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.hibernate.SpringImplicitNamingStrategy;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Les entités JPA des modules migrés vers SQL Server correspondent au schéma de leur changelog SQL Server (ST-70 b, ADR 0067) :
 * Hibernate valide chaque table et chaque colonne (existence et famille de type) avec les stratégies de nommage de Spring Boot. Un
 * module s'ajoute à la liste quand son changelog SQL Server est livré.
 */
@Tag(IntegrationPostgres.ETIQUETTE)
class EntitesJpaSqlServerTest {

    private static final String RACINE = "ca.vinaitsolution.pci.";

    @ParameterizedTest
    @ValueSource(strings = {"locataire", "organisation", "identite", "referentiel", "audit", "patient", "parcours", "integration",
        "laboratoire", "precaution", "surveillance", "alerte", "eclosion",
        "exposition", "analytique", "configuration", "evenement", "notification", "retention",
        "portabilite", "incident", "transmission", "mortalite", "soutien", "extraction"})
    void doitValiderLesEntitesDuModuleContreLeSchemaSqlServer(String module) {
        // Arrange
        List<Class<?>> entites = entites(module);
        StandardServiceRegistry registre = new StandardServiceRegistryBuilder()
                .applySetting("jakarta.persistence.nonJtaDataSource", BaseSqlServer.proprietaire())
                .applySetting("hibernate.hbm2ddl.auto", "validate")
                .applySetting("hibernate.physical_naming_strategy", CamelCaseToUnderscoresNamingStrategy.class.getName())
                .applySetting("hibernate.implicit_naming_strategy", SpringImplicitNamingStrategy.class.getName())
                .applySetting("hibernate.dialect_resolvers", ConfigurationDialecte.class.getName())
                .build();
        MetadataSources sources = new MetadataSources(registre);
        entites.forEach(sources::addAnnotatedClass);

        // Act
        Throwable erreur = catchThrowable(() -> fermer(sources.buildMetadata().buildSessionFactory()));

        // Assert
        assertThat(entites).isNotEmpty();
        assertThat(erreur).isNull();
    }

    private static void fermer(SessionFactory fabrique) {
        fabrique.close();
    }

    private static List<Class<?>> entites(String module) {
        ClassPathScanningCandidateComponentProvider analyse = new ClassPathScanningCandidateComponentProvider(false);
        analyse.addIncludeFilter(new AnnotationTypeFilter(Entity.class));
        return analyse.findCandidateComponents(RACINE + module).stream()
                .map(BeanDefinition::getBeanClassName)
                .<Class<?>>map(EntitesJpaSqlServerTest::charger)
                .toList();
    }

    private static Class<?> charger(String nom) {
        try {
            return Class.forName(nom);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(nom, e);
        }
    }
}
