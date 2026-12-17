package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import org.hibernate.engine.spi.PersistenceContext;
import org.hibernate.event.spi.EventSource;
import org.hibernate.event.spi.MergeContext;
import org.hibernate.event.spi.MergeEvent;
import org.hibernate.persister.entity.EntityPersister;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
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
}
