package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import org.hibernate.event.spi.AbstractDatabaseOperationEvent;
import org.hibernate.event.spi.MergeContext;
import org.hibernate.event.spi.MergeEvent;
import org.hibernate.event.spi.MergeEventListener;
import org.hibernate.event.spi.PostInsertEvent;
import org.hibernate.event.spi.PostInsertEventListener;
import org.hibernate.event.spi.PostLoadEvent;
import org.hibernate.event.spi.PostLoadEventListener;
import org.hibernate.event.spi.PostUpdateEvent;
import org.hibernate.event.spi.PostUpdateEventListener;
import org.hibernate.persister.entity.EntityPersister;

/**
 * Verrouillage optimiste sans version dans le domaine (ADR 0069). Les adaptateurs lisent une ligne dans une transaction, puis
 * enregistrent l'agrégat modifié dans une autre en fusionnant ({@code merge}) une entité JPA neuve : sa version n'est pas celle lue.
 * Cet écouteur la lui rend :
 * <ul>
 *   <li>à chaque chargement, la version de la ligne est notée pour la tentative en cours ({@link VersionsLues}) ;</li>
 *   <li>avant chaque fusion, l'entité détachée reçoit la version lue par la tentative ; Hibernate la compare à celle de la base et
 *       n'écrit qu'avec {@code WHERE version_ligne = ?} : une écriture concurrente intervenue depuis la lecture fait échouer la
 *       tentative ({@link VersionPerimee}), que le rejeu reprend sur l'état à jour ;</li>
 *   <li>hors de toute tentative (tâche technique, essai direct d'un adaptateur), ou pour une ligne que la tentative n'a pas lue,
 *       l'entité reçoit la version courante de la base : la dernière écriture l'emporte, comme avant cette décision ;</li>
 *   <li>une écriture de la tentative met à jour la version notée, pour qu'un second enregistrement du même geste ne se heurte pas à
 *       sa propre écriture.</li>
 * </ul>
 */
public class VerrouOptimiste implements PostLoadEventListener, MergeEventListener, PostUpdateEventListener, PostInsertEventListener {

    @Override
    public void onPostLoad(PostLoadEvent chargement) {
        EntityPersister entite = chargement.getPersister();
        if (entite.isVersioned()) {
            Object version = entite.getVersion(chargement.getEntity());
            RejeuInterblocage.versionsEnCours().ifPresent(versions -> versions.noterLecture(ligne(entite, chargement.getId()), version));
        }
    }

    @Override
    public void onMerge(MergeEvent fusion) {
        rendreLaVersionLue(fusion);
    }

    @Override
    public void onMerge(MergeEvent fusion, MergeContext dejaFusionnees) {
        rendreLaVersionLue(fusion);
    }

    @Override
    public void onPostUpdate(PostUpdateEvent ecriture) {
        noterEcriture(ecriture);
    }

    @Override
    public void onPostInsert(PostInsertEvent ecriture) {
        noterEcriture(ecriture);
    }

    @Override
    public boolean requiresPostCommitHandling(EntityPersister entite) {
        return false;
    }

    private static void rendreLaVersionLue(MergeEvent fusion) {
        Object detachee = fusion.getOriginal();
        var session = fusion.getSession();
        if (detachee == null || session.getPersistenceContextInternal().isEntryFor(detachee)) {
            return;
        }
        EntityPersister entite = session.getEntityPersister(fusion.getEntityName(), detachee);
        Object id = entite.isVersioned() ? entite.getIdentifier(detachee, session) : null;
        if (id == null) {
            return;
        }
        Object version = RejeuInterblocage.versionsEnCours().flatMap(versions -> versions.lue(ligne(entite, id)))
                .orElseGet(() -> entite.getCurrentVersion(id, session));
        if (version != null) {
            entite.setPropertyValue(detachee, entite.getVersionPropertyIndex(), version);
        }
    }

    private static void noterEcriture(AbstractDatabaseOperationEvent ecriture) {
        EntityPersister entite = ecriture.getPersister();
        if (entite.isVersioned()) {
            Object version = entite.getVersion(ecriture.getEntity());
            RejeuInterblocage.versionsEnCours().ifPresent(versions -> versions.noterEcriture(ligne(entite, ecriture.getId()), version));
        }
    }

    private static VersionsLues.Ligne ligne(EntityPersister entite, Object id) {
        return new VersionsLues.Ligne(entite.getRootEntityName(), id);
    }
}
