package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.jpa.ParametresOrganisationJpa;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Création « si absente » de la ligne d'un tenant (ST-70 d), exécutée sur chaque moteur : une seule ligne, valeurs déjà enregistrées
 * intactes. L'entité d'essai est celle des paramètres de structure, clé = tenant, présente dans les deux schémas.
 */
interface LigneDuTenantContrat {

    EntityManager entites();

    TransactionTemplate transaction();

    PorteeLocataire portee();

    @Test
    default void doitCreerLaLigneDuTenantQuandElleManque() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());

        // Act
        dansLeTenant(locataire, entites -> LigneDuTenant.creerSiAbsente(entites, ParametresOrganisationJpa.class, locataire.valeur()));

        // Assert
        assertThat(lignes(locataire)).hasSize(1);
    }

    @Test
    default void doitLaisserIntacteLaLigneDejaPresente() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID catalogue = UUID.randomUUID();
        dansLeTenant(locataire, entites -> {
            ParametresOrganisationJpa parametres = new ParametresOrganisationJpa(locataire.valeur());
            parametres.designer(catalogue, null, Instant.parse("2026-12-14T12:00:00Z"));
            entites.persist(parametres);
        });

        // Act
        dansLeTenant(locataire, entites -> LigneDuTenant.creerSiAbsente(entites, ParametresOrganisationJpa.class, locataire.valeur()));

        // Assert
        assertThat(lignes(locataire)).extracting(ParametresOrganisationJpa::catalogueTypes).containsExactly(catalogue);
    }

    private void dansLeTenant(LocataireId locataire, Consumer<EntityManager> action) {
        transaction().executeWithoutResult(statut -> {
            portee().appliquer(locataire);
            action.accept(entites());
        });
    }

    private List<ParametresOrganisationJpa> lignes(LocataireId locataire) {
        return transaction().execute(statut -> {
            portee().appliquer(locataire);
            return entites().createQuery("SELECT p FROM ParametresOrganisationJpa p", ParametresOrganisationJpa.class).getResultList();
        });
    }
}
