package ca.vinaitsolution.pci.parcours.infrastructure.publication;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.commande.AnnulerCommande;
import ca.vinaitsolution.pci.parcours.application.commande.CompleterSejourCommande;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.AdmettreGestionnaire;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.AnnulerGestionnaire;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.CompleterSejourGestionnaire;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.PasserGestionnaire;
import ca.vinaitsolution.pci.parcours.application.vue.AnnulationVue;
import ca.vinaitsolution.pci.parcours.application.vue.CompletionVue;
import ca.vinaitsolution.pci.parcours.infrastructure.publication.adaptateur.EnregistrementParcoursAdaptateur;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Port publié du parcours : chaque mouvement reçu d'un autre module est confié au cas d'utilisation correspondant, issue comprise. */
class EnregistrementParcoursAdaptateurTest {

    private static final LocataireId TENANT = new LocataireId(UUID.fromString("00000000-0000-4000-8000-000000000001"));

    private final AnnulerGestionnaire annulation = mock(AnnulerGestionnaire.class);
    private final CompleterSejourGestionnaire completion = mock(CompleterSejourGestionnaire.class);
    private final EnregistrementParcoursAdaptateur enregistrement = new EnregistrementParcoursAdaptateur(mock(AdmettreGestionnaire.class),
            mock(PasserGestionnaire.class), annulation, completion);

    @Test
    void doitRendreLIssueDeLaCompletionDuSejour() {
        // Arrange
        CompletionVue completee = mock(CompletionVue.class);
        when(completion.traiter(any())).thenReturn(false);

        // Act
        boolean complete = enregistrement.completer(TENANT, completee);

        // Assert
        assertThat(complete).isFalse();
        verify(completion).traiter(new CompleterSejourCommande(TENANT, completee));
    }

    @Test
    void doitConfierLAnnulationAuCasDUtilisation() {
        // Arrange
        AnnulationVue annulee = mock(AnnulationVue.class);

        // Act
        enregistrement.annuler(TENANT, annulee);

        // Assert
        verify(annulation).traiter(new AnnulerCommande(TENANT, annulee));
    }
}
