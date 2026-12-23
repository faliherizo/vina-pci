package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import org.hibernate.engine.spi.PersistenceContext;
import org.hibernate.event.spi.EventSource;
import org.hibernate.event.spi.MergeContext;
import org.hibernate.event.spi.MergeEvent;
import org.hibernate.event.spi.PostInsertEvent;
import org.hibernate.event.spi.PostLoadEvent;
import org.hibernate.event.spi.PostUpdateEvent;
import org.hibernate.persister.entity.EntityPersister;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * ADR 0069 : cas que les essais sur base n'atteignent pas. Une entité déjà gérée par la session porte sa propre version (fusion en
 * cascade comprise) et une fusion sans original n'a rien à corriger ; l'écouteur ne touche alors à aucune version.
 */
class VerrouOptimisteTest {

    private final VerrouOptimiste verrou = new VerrouOptimiste();

    private final EventSource session = mock(EventSource.class);

    private final PersistenceContext contexte = mock(PersistenceContext.class);

    @Test
    void doitLaisserSaVersionAUneEntiteDejaGereeFusionneeEnCascade() {
        // Arrange
        Object geree = new Object();
        when(session.getPersistenceContextInternal()).thenReturn(contexte);
        when(contexte.isEntryFor(geree)).thenReturn(true);
        MergeEvent fusion = mock(MergeEvent.class);
        when(fusion.getOriginal()).thenReturn(geree);
        when(fusion.getSession()).thenReturn(session);

        // Act
        verrou.onMerge(fusion, mock(MergeContext.class));

        // Assert
        verify(session, never()).getEntityPersister(any(), any());
    }

    @Test
    void doitIgnorerUneFusionSansOriginal() {
        // Arrange
        MergeEvent fusion = mock(MergeEvent.class);
        when(fusion.getSession()).thenReturn(session);

        // Act
        verrou.onMerge(fusion);

        // Assert
        verify(session, never()).getPersistenceContextInternal();
    }

    @Test
    void doitTraiterLesEcrituresAvantLaValidation() {
        // Act
        boolean apresValidation = verrou.requiresPostCommitHandling(mock(EntityPersister.class));

        // Assert
        assertThat(apresValidation).isFalse();
    }

    @Test
    void doitRendreALaFusionLaVersionLueParLaTentativePourCetteLigne() {
        // Arrange
        EntityPersister entite = entite("Precaution", 9L);
        EntityPersister autre = entite("Isolement", 0L);
        Object detachee = detachee(entite, 7L);

        // Act
        new RejeuInterblocage(attente -> { }).rejouer(() -> {
            verrou.onPostLoad(chargement(autre, 7L, 5L));
            verrou.onPostLoad(chargement(entite, 7L, 3L));
            verrou.onMerge(fusion(detachee, "Precaution"));
            return null;
        });

        // Assert
        verify(entite).setPropertyValue(detachee, 2, 3L);
        verify(entite, never()).getCurrentVersion(any(), any());
    }

    @Test
    void doitGarderLaPremiereVersionLueDUneLigne() {
        // Arrange
        EntityPersister entite = entite("Precaution", 9L);
        Object detachee = detachee(entite, 7L);

        // Act
        new RejeuInterblocage(attente -> { }).rejouer(() -> {
            verrou.onPostLoad(chargement(entite, 7L, 3L));
            verrou.onPostLoad(chargement(entite, 7L, 4L));
            verrou.onMerge(fusion(detachee, "Precaution"), mock(MergeContext.class));
            return null;
        });

        // Assert
        verify(entite).setPropertyValue(detachee, 2, 3L);
    }

    @Test
    void doitRendreLaVersionEcriteParLaTentativeApresUneMiseAJour() {
        // Arrange
        EntityPersister entite = entite("Precaution", 9L);
        Object detachee = detachee(entite, 7L);
        PostUpdateEvent ecriture = mock(PostUpdateEvent.class);
        Object ecrite = versionnee(entite, 4L);
        when(ecriture.getPersister()).thenReturn(entite);
        when(ecriture.getEntity()).thenReturn(ecrite);
        when(ecriture.getId()).thenReturn(7L);

        // Act
        new RejeuInterblocage(attente -> { }).rejouer(() -> {
            verrou.onPostLoad(chargement(entite, 7L, 3L));
            verrou.onPostUpdate(ecriture);
            verrou.onMerge(fusion(detachee, "Precaution"));
            return null;
        });

        // Assert
        verify(entite).setPropertyValue(detachee, 2, 4L);
    }

    @Test
    void doitRendreLaVersionEcriteParLaTentativeApresUneInsertion() {
        // Arrange
        EntityPersister entite = entite("Precaution", 9L);
        Object detachee = detachee(entite, 7L);
        PostInsertEvent ecriture = mock(PostInsertEvent.class);
        Object ecrite = versionnee(entite, 1L);
        when(ecriture.getPersister()).thenReturn(entite);
        when(ecriture.getEntity()).thenReturn(ecrite);
        when(ecriture.getId()).thenReturn(7L);

        // Act
        new RejeuInterblocage(attente -> { }).rejouer(() -> {
            verrou.onPostInsert(ecriture);
            verrou.onMerge(fusion(detachee, "Precaution"));
            return null;
        });

        // Assert
        verify(entite).setPropertyValue(detachee, 2, 1L);
    }

    @Test
    void doitRendreLaVersionCouranteDeLaBaseHorsDeToutRejeu() {
        // Arrange
        EntityPersister entite = entite("Precaution", 9L);
        Object detachee = detachee(entite, 7L);
        verrou.onPostLoad(chargement(entite, 7L, 3L));

        // Act
        verrou.onMerge(fusion(detachee, "Precaution"));

        // Assert
        verify(entite).setPropertyValue(detachee, 2, 9L);
    }

    @Test
    void doitLaisserIntacteUneEntiteDontLaBaseNeConnaitAucuneVersion() {
        // Arrange
        EntityPersister entite = entite("Precaution", null);
        Object detachee = detachee(entite, 7L);

        // Act
        verrou.onMerge(fusion(detachee, "Precaution"));

        // Assert
        verify(entite, never()).setPropertyValue(any(), anyInt(), any());
    }

    @Test
    void doitIgnorerUneEntiteNonVersionnee() {
        // Arrange
        EntityPersister entite = mock(EntityPersister.class);
        Object detachee = new Object();
        when(session.getPersistenceContextInternal()).thenReturn(contexte);
        when(session.getEntityPersister("Note", detachee)).thenReturn(entite);
        when(entite.getIdentifier(detachee, session)).thenReturn(7L);
        when(entite.getCurrentVersion(any(), any())).thenReturn(9L);

        // Act
        new RejeuInterblocage(attente -> { }).rejouer(() -> {
            verrou.onPostLoad(chargement(entite, 7L, 3L));
            verrou.onMerge(fusion(detachee, "Note"));
            return null;
        });

        // Assert
        verify(entite, never()).getVersion(any());
        verify(entite, never()).setPropertyValue(any(), anyInt(), any());
    }

    private EntityPersister entite(String nom, Long versionCourante) {
        EntityPersister entite = mock(EntityPersister.class);
        when(entite.isVersioned()).thenReturn(true);
        when(entite.getRootEntityName()).thenReturn(nom);
        when(entite.getVersionPropertyIndex()).thenReturn(2);
        when(entite.getCurrentVersion(any(), any())).thenReturn(versionCourante);
        return entite;
    }

    private Object detachee(EntityPersister entite, Object id) {
        Object detachee = new Object();
        when(session.getPersistenceContextInternal()).thenReturn(contexte);
        when(session.getEntityPersister(any(), any())).thenReturn(entite);
        when(entite.getIdentifier(detachee, session)).thenReturn(id);
        return detachee;
    }

    private static Object versionnee(EntityPersister entite, Object version) {
        Object instance = new Object();
        when(entite.getVersion(instance)).thenReturn(version);
        return instance;
    }

    private static PostLoadEvent chargement(EntityPersister entite, Object id, Object version) {
        PostLoadEvent chargement = mock(PostLoadEvent.class);
        Object chargee = versionnee(entite, version);
        when(chargement.getPersister()).thenReturn(entite);
        when(chargement.getEntity()).thenReturn(chargee);
        when(chargement.getId()).thenReturn(id);
        return chargement;
    }

    private MergeEvent fusion(Object detachee, String nom) {
        MergeEvent fusion = mock(MergeEvent.class);
        when(fusion.getOriginal()).thenReturn(detachee);
        when(fusion.getSession()).thenReturn(session);
        when(fusion.getEntityName()).thenReturn(nom);
        return fusion;
    }
}
