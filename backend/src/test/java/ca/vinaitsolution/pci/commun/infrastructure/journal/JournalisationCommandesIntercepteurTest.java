package ca.vinaitsolution.pci.commun.infrastructure.journal;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Journalisation des commandes : la durée est consignée sans rien changer au résultat rendu par le gestionnaire. */
class JournalisationCommandesIntercepteurTest {

    @Test
    void doitRendreLeResultatDuGestionnaire() throws Throwable {
        // Arrange
        Signature signature = mock(Signature.class);
        doReturn(JournalisationCommandesIntercepteurTest.class).when(signature).getDeclaringType();
        ProceedingJoinPoint commande = mock(ProceedingJoinPoint.class);
        when(commande.getSignature()).thenReturn(signature);
        when(commande.proceed()).thenReturn("identifiant-cree");

        // Act
        Object resultat = new JournalisationCommandesIntercepteur().journaliser(commande);

        // Assert
        assertThat(resultat).isEqualTo("identifiant-cree");
    }
}
