package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.hibernate.query.criteria.HibernateCriteriaBuilder;
import org.hibernate.query.criteria.JpaCriteriaInsertValues;
import org.hibernate.query.criteria.JpaRoot;

import java.util.UUID;

/**
 * Ligne de paramètres d'un tenant, clé = tenant, colonnes à leur valeur par défaut (ST-70 d, ADR 0039) : la créer si elle manque,
 * en une instruction, pour que deux premières désignations concurrentes n'en insèrent qu'une. La clause de conflit de Hibernate
 * est traduite par le dialecte de chaque moteur ; aucun SQL propre à un moteur. Sur SQL Server, « ne rien faire » devient un
 * {@code INSERT} simple dont Hibernate neutralise la violation de clé (0 ligne) : sûr en concurrence, contrairement à un
 * {@code MERGE} sans {@code HOLDLOCK}, mais la violation reste consignée en avertissement par {@code org.hibernate.orm.jdbc.error}.
 */
public final class LigneDuTenant {

    private LigneDuTenant() {
    }

    /** L'attribut identifiant de l'entité (le tenant) est lu dans le métamodèle : aucune entité n'a à le nommer. */
    public static <T> void creerSiAbsente(EntityManager entites, Class<T> entite, UUID locataire) {
        Session session = entites.unwrap(Session.class);
        HibernateCriteriaBuilder cb = session.getCriteriaBuilder();
        JpaCriteriaInsertValues<T> insertion = cb.createCriteriaInsertValues(entite);
        JpaRoot<T> cible = insertion.getTarget();
        String identifiant = entites.getMetamodel().entity(entite).getId(UUID.class).getName();
        insertion.setInsertionTargetPaths(cible.get(identifiant));
        insertion.values(cb.values(cb.value(locataire)));
        insertion.onConflict().onConflictDoNothing();
        session.createMutationQuery(insertion).executeUpdate();
    }
}
